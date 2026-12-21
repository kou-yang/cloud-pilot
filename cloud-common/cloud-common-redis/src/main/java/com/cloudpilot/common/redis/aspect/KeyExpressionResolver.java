package com.cloudpilot.common.redis.aspect;

import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

/**
 * 切面 SpEL 表达式解析工具
 */
final class KeyExpressionResolver {

    private static final ExpressionParser PARSER = new SpelExpressionParser();

    private KeyExpressionResolver() {
    }

    /**
     * 解析 SpEL 表达式，支持 #参数名 和 #args[0]
     */
    static String resolve(String expression, JoinPoint joinPoint) {
        if (StringUtils.isBlank(expression)) {
            return null;
        }
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        StandardEvaluationContext context = new StandardEvaluationContext();
        Object[] args = joinPoint.getArgs();
        context.setVariable("args", args);
        String[] names = signature.getParameterNames();
        if (names != null) {
            for (int i = 0; i < names.length && i < args.length; i++) {
                context.setVariable(names[i], args[i]);
            }
        }
        Object value = PARSER.parseExpression(expression).getValue(context);
        return value == null ? null : String.valueOf(value);
    }
}
