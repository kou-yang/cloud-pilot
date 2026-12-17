package com.cloudpilot.common.security.config;

import com.cloudpilot.common.base.jwt.JwtProperties;
import com.cloudpilot.common.base.jwt.JwtUtils;
import com.cloudpilot.common.redis.config.CloudRedisAutoConfiguration;
import com.cloudpilot.common.redis.service.RedisService;
import com.cloudpilot.common.security.aspect.PreAuthAspect;
import com.cloudpilot.common.security.auth.BaseAuthFun;
import com.cloudpilot.common.security.interceptor.AuthInterceptor;
import com.cloudpilot.common.security.service.TokenService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * 安全公共模块自动装配
 */
@AutoConfiguration(after = CloudRedisAutoConfiguration.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableConfigurationProperties(SecurityProperties.class)
public class CloudSecurityAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    @ConditionalOnMissingBean
    public TokenService tokenService(JwtUtils jwtUtils, JwtProperties jwtProperties, RedisService redisService) {
        return new TokenService(jwtUtils, jwtProperties, redisService);
    }

    @Bean
    @ConditionalOnMissingBean
    public AuthInterceptor authInterceptor(TokenService tokenService) {
        return new AuthInterceptor(tokenService);
    }

    @Bean
    @ConditionalOnMissingBean(name = "securityWebMvcConfigurer")
    public WebMvcConfigurer securityWebMvcConfigurer(AuthInterceptor authInterceptor, SecurityProperties securityProperties) {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                List<String> permitUrls = securityProperties.getPermitUrls();
                String[] excludes = permitUrls == null ? new String[0] : permitUrls.toArray(String[]::new);
                registry.addInterceptor(authInterceptor)
                        .order(1)
                        .addPathPatterns("/**")
                        .excludePathPatterns(excludes);
            }
        };
    }

    @Bean
    @ConditionalOnMissingBean
    public BaseAuthFun baseAuthFun() {
        return new BaseAuthFun();
    }

    @Bean
    @ConditionalOnMissingBean
    public PreAuthAspect preAuthAspect(BaseAuthFun baseAuthFun) {
        return new PreAuthAspect(baseAuthFun);
    }
}
