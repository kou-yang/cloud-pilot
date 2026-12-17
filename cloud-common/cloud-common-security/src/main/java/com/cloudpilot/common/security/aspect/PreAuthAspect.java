package com.cloudpilot.common.security.aspect;

import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.security.annotation.PreAuth;
import com.cloudpilot.common.security.auth.BaseAuthFun;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.lang.reflect.Method;

/**
 * 接口权限校验切面
 */
@Aspect
@RequiredArgsConstructor
public class PreAuthAspect {

    private final BaseAuthFun baseAuthFun;
    private final ExpressionParser expressionParser = new SpelExpressionParser();
    private final DefaultParameterNameDiscoverer parameterNameDiscoverer = new DefaultParameterNameDiscoverer();

    @Pointcut("@annotation(com.cloudpilot.common.security.annotation.PreAuth) || @within(com.cloudpilot.common.security.annotation.PreAuth)")
    public void pointcut() {
    }

    @Around("pointcut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        Method method = ((MethodSignature) point.getSignature()).getMethod();
        PreAuth preAuth = method.getAnnotation(PreAuth.class);
        if (preAuth == null) {
            preAuth = point.getTarget().getClass().getAnnotation(PreAuth.class);
        }
        if (preAuth == null) {
            return point.proceed();
        }
        if (hasAuth(point, method, preAuth.value())) {
            return point.proceed();
        }
        if (StringUtils.isNotBlank(preAuth.message())) {
            throw new BusinessException(CommonErrorEnum.NO_AUTH_ERROR, preAuth.message());
        }
        throw new BusinessException(CommonErrorEnum.NO_AUTH_ERROR);
    }

    private boolean hasAuth(ProceedingJoinPoint point, Method method, String condition) {
        if (StringUtils.isBlank(condition)) {
            return false;
        }
        Expression expression = expressionParser.parseExpression(condition);
        StandardEvaluationContext context = new StandardEvaluationContext(baseAuthFun);
        String[] paramNames = parameterNameDiscoverer.getParameterNames(method);
        if (paramNames != null) {
            Object[] args = point.getArgs();
            for (int i = 0; i < paramNames.length; i++) {
                context.setVariable(paramNames[i], args[i]);
            }
        }
        return Boolean.TRUE.equals(expression.getValue(context, Boolean.class));
    }
}
