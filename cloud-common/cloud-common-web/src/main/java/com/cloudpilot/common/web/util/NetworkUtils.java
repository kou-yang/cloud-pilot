package com.cloudpilot.common.web.util;

import com.cloudpilot.common.base.constant.HeaderConstants;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;

/**
 * IP 地址工具类
 */
public class NetworkUtils {

    /**
     * 获取请求的客户端 IP 地址
     *
     * <p>优先读取网关解析并重写后的可信 X-Client-IP 头；不存在时（如直连服务）回退为 TCP 对端地址。
     * 不再信任外部可伪造的 X-Forwarded-For / X-Real-IP 等请求头。</p>
     */
    public static String getIpAddress(HttpServletRequest request) {
        String clientIp = request.getHeader(HeaderConstants.CLIENT_IP);
        if (StringUtils.isNotBlank(clientIp)) {
            return clientIp.trim();
        }
        return request.getRemoteAddr();
    }
}
