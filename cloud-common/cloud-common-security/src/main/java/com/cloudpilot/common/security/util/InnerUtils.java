package com.cloudpilot.common.security.util;

import com.cloudpilot.common.security.annotation.Inner;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.method.HandlerMethod;

/**
 * 内部接口注解解析工具
 */
public class InnerUtils {

    /**
     * 判断处理器是否标记了内部接口注解（方法或类级别）
     */
    public static boolean isInner(Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return false;
        }
        return handlerMethod.hasMethodAnnotation(Inner.class)
                || AnnotatedElementUtils.hasAnnotation(handlerMethod.getBeanType(), Inner.class);
    }
}
