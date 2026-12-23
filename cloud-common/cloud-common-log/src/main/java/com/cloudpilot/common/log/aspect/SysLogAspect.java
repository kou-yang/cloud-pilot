package com.cloudpilot.common.log.aspect;

import com.cloudpilot.api.system.dto.SysLogDTO;
import com.cloudpilot.common.base.constant.TraceConstants;
import com.cloudpilot.common.log.annotation.SysLog;
import com.cloudpilot.common.log.reporter.SysLogReporter;
import com.cloudpilot.common.security.context.UserHolder;
import com.cloudpilot.common.security.model.LoginUser;
import com.cloudpilot.common.web.util.NetworkUtils;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.MDC;
import org.springframework.core.io.InputStreamSource;
import org.springframework.validation.BindingResult;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.Executor;

/**
 * 操作日志切面：拦截标记 {@link SysLog} 的接口，采集操作信息并异步上报
 */
@Slf4j
@Aspect
@RequiredArgsConstructor
public class SysLogAspect {

    private static final int MAX_PARAM_LENGTH = 4000;
    private static final int MAX_ERROR_LENGTH = 1000;
    private static final String MASK = "******";
    private static final List<String> SENSITIVE_KEYWORDS = List.of("password", "secret", "token");

    private final SysLogReporter reporter;
    private final Executor sysLogExecutor;
    private final ObjectMapper objectMapper;
    private final String applicationName;

    @Around("@annotation(sysLog)")
    public Object around(ProceedingJoinPoint joinPoint, SysLog sysLog) throws Throwable {
        long start = System.currentTimeMillis();
        Throwable exception = null;
        try {
            return joinPoint.proceed();
        } catch (Throwable e) {
            exception = e;
            throw e;
        } finally {
            reportQuietly(joinPoint, sysLog, start, exception);
        }
    }

    private void reportQuietly(ProceedingJoinPoint joinPoint, SysLog sysLog, long start, Throwable exception) {
        try {
            SysLogDTO dto = buildLog(joinPoint, sysLog, start, exception);
            sysLogExecutor.execute(() -> {
                try {
                    reporter.report(dto);
                } catch (Exception e) {
                    log.warn("操作日志上报失败，operation={}，原因：{}", dto.getOperation(), e.getMessage());
                }
            });
        } catch (Exception e) {
            log.warn("操作日志构建失败，原因：{}", e.getMessage());
        }
    }

    private SysLogDTO buildLog(ProceedingJoinPoint joinPoint, SysLog sysLog, long start, Throwable exception) {
        HttpServletRequest request = currentRequest();
        String requestMethod = request == null ? null : request.getMethod();
        String requestUri = request == null ? null : request.getRequestURI();
        String ip = request == null ? null : NetworkUtils.getIpAddress(request);
        LoginUser loginUser = UserHolder.get();
        long costTime = System.currentTimeMillis() - start;
        boolean success = exception == null;
        String errorMsg = success ? null
                : truncate(StringUtils.defaultIfBlank(exception.getMessage(), exception.getClass().getName()),
                MAX_ERROR_LENGTH);
        return SysLogDTO.builder()
                .traceId(MDC.get(TraceConstants.TRACE_ID_MDC_KEY))
                .level(success ? "INFO" : "ERROR")
                .time(LocalDateTime.now())
                .content(buildContent(sysLog, requestMethod, requestUri, costTime, success, errorMsg))
                .userId(loginUser == null ? null : loginUser.getUserId())
                .service(applicationName)
                .module(sysLog.module())
                .operation(sysLog.operation())
                .method(joinPoint.getSignature().getDeclaringTypeName() + "#" + joinPoint.getSignature().getName())
                .requestMethod(requestMethod)
                .requestUri(requestUri)
                .requestParams(serializeParams(joinPoint.getArgs()))
                .costTime(costTime)
                .success(success)
                .errorMsg(errorMsg)
                .ip(ip)
                .build();
    }

    private String buildContent(SysLog sysLog, String requestMethod, String requestUri,
                                long costTime, boolean success, String errorMsg) {
        StringBuilder content = new StringBuilder();
        if (StringUtils.isNotBlank(sysLog.module())) {
            content.append("[").append(sysLog.module()).append("] ");
        }
        if (StringUtils.isNotBlank(sysLog.operation())) {
            content.append(sysLog.operation());
        }
        if (requestMethod != null) {
            content.append(" ").append(requestMethod).append(" ").append(requestUri);
        }
        content.append("，耗时 ").append(costTime).append("ms，").append(success ? "成功" : "失败：" + errorMsg);
        return content.toString();
    }

    private String serializeParams(Object[] args) {
        if (args == null || args.length == 0) {
            return null;
        }
        List<Object> safeArgs = new ArrayList<>();
        for (Object arg : args) {
            if (arg == null || arg instanceof HttpServletRequest || arg instanceof HttpServletResponse
                    || arg instanceof BindingResult || arg instanceof MultipartFile || arg instanceof InputStreamSource) {
                continue;
            }
            safeArgs.add(arg);
        }
        if (safeArgs.isEmpty()) {
            return null;
        }
        try {
            JsonNode node = objectMapper.valueToTree(safeArgs);
            maskSensitive(node);
            return truncate(objectMapper.writeValueAsString(node), MAX_PARAM_LENGTH);
        } catch (Exception e) {
            return truncate(safeArgs.toString(), MAX_PARAM_LENGTH);
        }
    }

    private void maskSensitive(JsonNode node) {
        if (node instanceof ObjectNode objectNode) {
            List<String> sensitiveFields = new ArrayList<>();
            Iterator<Map.Entry<String, JsonNode>> fields = objectNode.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                String fieldName = entry.getKey().toLowerCase(Locale.ROOT);
                if (SENSITIVE_KEYWORDS.stream().anyMatch(fieldName::contains)) {
                    sensitiveFields.add(entry.getKey());
                } else {
                    maskSensitive(entry.getValue());
                }
            }
            sensitiveFields.forEach(name -> objectNode.set(name, TextNode.valueOf(MASK)));
        } else if (node instanceof ArrayNode arrayNode) {
            arrayNode.forEach(this::maskSensitive);
        }
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }

    private HttpServletRequest currentRequest() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servletAttributes) {
            return servletAttributes.getRequest();
        }
        return null;
    }
}
