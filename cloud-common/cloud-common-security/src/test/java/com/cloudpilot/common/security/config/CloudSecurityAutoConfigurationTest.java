package com.cloudpilot.common.security.config;

import com.cloudpilot.common.base.config.CloudBaseAutoConfiguration;
import com.cloudpilot.common.base.context.UserContext;
import com.cloudpilot.common.base.jwt.JwtUtils;
import com.cloudpilot.common.redis.service.RedisService;
import com.cloudpilot.common.security.aspect.PreAuthAspect;
import com.cloudpilot.common.security.auth.BaseAuthFun;
import com.cloudpilot.common.security.interceptor.AuthInterceptor;
import com.cloudpilot.common.security.interceptor.InternalAuthInterceptor;
import com.cloudpilot.common.security.service.TokenService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class CloudSecurityAutoConfigurationTest {

    private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
            .withBean(RedisService.class, () -> mock(RedisService.class))
            .withBean(StringRedisTemplate.class, () -> mock(StringRedisTemplate.class))
            .withConfiguration(AutoConfigurations.of(CloudBaseAutoConfiguration.class, CloudSecurityAutoConfiguration.class));

    @Test
    void shouldRegisterSecurityBeans() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(JwtUtils.class);
            assertThat(context).hasSingleBean(TokenService.class);
            assertThat(context).hasSingleBean(AuthInterceptor.class);
            assertThat(context).hasSingleBean(InternalAuthInterceptor.class);
            assertThat(context).hasSingleBean(BaseAuthFun.class);
            assertThat(context).hasSingleBean(UserContext.class);
            assertThat(context).hasSingleBean(PreAuthAspect.class);
            assertThat(context).hasSingleBean(PasswordEncoder.class);
            assertThat(context).hasSingleBean(WebMvcConfigurer.class);
        });
    }
}
