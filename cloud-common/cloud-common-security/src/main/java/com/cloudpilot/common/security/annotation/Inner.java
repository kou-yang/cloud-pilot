package com.cloudpilot.common.security.annotation;

import java.lang.annotation.*;

/**
 * 内部接口注解：标记仅允许服务间 Feign 调用的接口方法或类
 *
 * <p>标记后跳过用户登录鉴权，改为校验服务间调用凭证（X-Internal-Token + X-Internal-Request），
 * 网关会剥离外部请求携带的这两个请求头，避免外部通过网关伪造内部调用；
 * 内部接口不加载用户上下文（UserHolder 为空），如需用户信息请通过参数显式传递。</p>
 */
@Documented
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface Inner {
}
