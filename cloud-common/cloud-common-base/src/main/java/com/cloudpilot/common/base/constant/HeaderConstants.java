package com.cloudpilot.common.base.constant;

/**
 * HTTP 请求头常量
 */
public interface HeaderConstants {

    String AUTHORIZATION = "Authorization";

    String BEARER_PREFIX = "Bearer ";

    String INTERNAL_REQUEST = "X-Internal-Request";

    String INTERNAL_TOKEN = "X-Internal-Token";

    /**
     * 网关注入的登录用户 ID
     */
    String USER_ID = "X-User-Id";

    /**
     * 网关注入的设备指纹
     */
    String DEVICE_FINGERPRINT = "X-Device-Fingerprint";

    /**
     * 网关解析后注入的客户端真实 IP（网关会先清理外部传入的同名头及 X-Forwarded-For、X-Real-IP）
     */
    String CLIENT_IP = "X-Client-IP";
}
