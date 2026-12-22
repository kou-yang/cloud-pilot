package com.cloudpilot.common.security.config;

import com.cloudpilot.common.base.config.InternalProperties;
import com.cloudpilot.common.base.context.UserContext;
import com.cloudpilot.common.base.jwt.JwtProperties;
import com.cloudpilot.common.base.jwt.JwtUtils;
import com.cloudpilot.common.redis.config.CloudRedisAutoConfiguration;
import com.cloudpilot.common.redis.service.RedisService;
import com.cloudpilot.common.security.aspect.PreAuthAspect;
import com.cloudpilot.common.security.auth.BaseAuthFun;
import com.cloudpilot.common.security.context.UserHolder;
import com.cloudpilot.common.security.interceptor.AuthInterceptor;
import com.cloudpilot.common.security.interceptor.InternalAuthInterceptor;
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

import java.util.ArrayList;
import java.util.List;

/**
 * 安全公共模块自动装配
 */
@AutoConfiguration(after = CloudRedisAutoConfiguration.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableConfigurationProperties(SecurityProperties.class)
public class CloudSecurityAutoConfiguration {

    private static final List<String> INTERNAL_URL_PATTERNS = List.of("/inner/**");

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
    public AuthInterceptor authInterceptor(TokenService tokenService, InternalProperties internalProperties) {
        return new AuthInterceptor(tokenService, internalProperties);
    }

    @Bean
    @ConditionalOnMissingBean
    public InternalAuthInterceptor internalAuthInterceptor(InternalProperties internalProperties) {
        return new InternalAuthInterceptor(internalProperties);
    }

    @Bean
    @ConditionalOnMissingBean(name = "securityWebMvcConfigurer")
    public WebMvcConfigurer securityWebMvcConfigurer(AuthInterceptor authInterceptor,
                                                      InternalAuthInterceptor internalAuthInterceptor,
                                                      SecurityProperties securityProperties) {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                List<String> excludes = new ArrayList<>();
                if (securityProperties.getPermitUrls() != null) {
                    excludes.addAll(securityProperties.getPermitUrls());
                }
                excludes.addAll(INTERNAL_URL_PATTERNS);
                registry.addInterceptor(authInterceptor)
                        .order(1)
                        .addPathPatterns("/**")
                        .excludePathPatterns(excludes.toArray(String[]::new));
                registry.addInterceptor(internalAuthInterceptor)
                        .order(1)
                        .addPathPatterns(INTERNAL_URL_PATTERNS.toArray(String[]::new));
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
    public UserContext userContext() {
        return UserHolder.INSTANCE;
    }

    @Bean
    @ConditionalOnMissingBean
    public PreAuthAspect preAuthAspect(BaseAuthFun baseAuthFun) {
        return new PreAuthAspect(baseAuthFun);
    }
}
