package com.cloudpilot.common.web.aspect;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.time.temporal.TemporalAccessor;
import java.util.*;

/**
 * Controller 请求日志切面，记录请求方法、URL、请求体、处理器和耗时
 */
@Slf4j
@Aspect
@RequiredArgsConstructor
public class RequestLogAspect {

    private static final String MASK = "******";
    private static final String FILE_ARGS = "[file]";
    private static final List<String> SENSITIVE_KEYWORDS = List.of("password", "token", "secret", "authorization");

    private final ObjectMapper objectMapper;

    @Around("@within(org.springframework.web.bind.annotation.RestController)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String httpMethod = "";
        String url = "";
        String contentType = null;
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            httpMethod = request.getMethod();
            url = buildUrl(request);
            contentType = request.getContentType();
        }
        String handler = joinPoint.getSignature().toShortString();
        String args = formatArgs(joinPoint, contentType);
        String argsPart = args.isEmpty() ? "" : " args=" + args;
        try {
            Object result = joinPoint.proceed();
            log.info("{} {}{} -> {} cost={}ms", httpMethod, url, argsPart, handler,
                    System.currentTimeMillis() - start);
            return result;
        } catch (Throwable e) {
            log.error("{} {}{} -> {} cost={}ms error={}", httpMethod, url, argsPart, handler,
                    System.currentTimeMillis() - start, e.getMessage());
            throw e;
        }
    }

    String buildUrl(HttpServletRequest request) {
        String query = request.getQueryString();
        return StringUtils.hasText(query) ? request.getRequestURI() + "?" + query : request.getRequestURI();
    }

    String formatArgs(ProceedingJoinPoint joinPoint, String contentType) {
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0) {
            return "";
        }
        String[] names = ((MethodSignature) joinPoint.getSignature()).getParameterNames();
        Map<String, Object> bodyMap = new LinkedHashMap<>();
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            if (arg instanceof MultipartFile || arg instanceof MultipartFile[]) {
                return FILE_ARGS;
            }
            if (arg == null || isIgnoredArg(arg)) {
                continue;
            }
            // URL 上的路径参数/查询参数（简单类型）直接从 URL 体现，不再重复打印
            if (isSimpleValue(arg) && !isJsonContentType(contentType)) {
                continue;
            }
            String name = names != null && i < names.length ? names[i] : "arg" + i;
            bodyMap.put(name, arg);
        }
        if (bodyMap.isEmpty()) {
            return "";
        }
        if (bodyMap.size() == 1) {
            return toJson(bodyMap.values().iterator().next());
        }
        return toJson(bodyMap);
    }

    private String toJson(Object value) {
        try {
            JsonNode node = objectMapper.valueToTree(value);
            maskSensitive(node);
            return objectMapper.writeValueAsString(node);
        } catch (JsonProcessingException | IllegalArgumentException e) {
            return "[unserializable]";
        }
    }

    private boolean isIgnoredArg(Object arg) {
        return arg instanceof ServletRequest || arg instanceof ServletResponse
                || arg instanceof BindingResult;
    }

    private boolean isSimpleValue(Object arg) {
        return arg instanceof CharSequence || arg instanceof Number || arg instanceof Boolean
                || arg instanceof Character || arg instanceof Enum<?> || arg instanceof TemporalAccessor
                || arg instanceof Date || arg instanceof UUID;
    }

    private boolean isJsonContentType(String contentType) {
        return contentType != null && contentType.toLowerCase(Locale.ROOT).contains("json");
    }

    private void maskSensitive(JsonNode node) {
        if (node instanceof ObjectNode objectNode) {
            List<String> fieldNames = new ArrayList<>();
            objectNode.fieldNames().forEachRemaining(fieldNames::add);
            for (String fieldName : fieldNames) {
                if (isSensitiveKey(fieldName)) {
                    objectNode.put(fieldName, MASK);
                } else {
                    maskSensitive(objectNode.get(fieldName));
                }
            }
        } else if (node instanceof ArrayNode arrayNode) {
            arrayNode.forEach(this::maskSensitive);
        }
    }

    private boolean isSensitiveKey(String key) {
        String lower = key.toLowerCase(Locale.ROOT);
        return SENSITIVE_KEYWORDS.stream().anyMatch(lower::contains);
    }
}
