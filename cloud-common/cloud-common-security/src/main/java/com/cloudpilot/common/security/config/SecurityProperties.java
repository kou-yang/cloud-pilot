package com.cloudpilot.common.security.config;

import com.cloudpilot.common.security.constant.SecurityConstants;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 安全配置
 */
@Data
@ConfigurationProperties(prefix = "security")
public class SecurityProperties {

    /**
     * 免登录放行路径
     */
    private List<String> permitUrls = new ArrayList<>(SecurityConstants.DEFAULT_PERMIT_URLS);
}
