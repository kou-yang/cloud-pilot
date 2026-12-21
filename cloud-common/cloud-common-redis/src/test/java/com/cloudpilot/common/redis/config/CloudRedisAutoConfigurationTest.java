package com.cloudpilot.common.redis.config;

import com.cloudpilot.common.redis.aspect.IdempotentAspect;
import com.cloudpilot.common.redis.aspect.RateLimiterAspect;
import com.cloudpilot.common.redis.aspect.RedissonLockAspect;
import com.cloudpilot.common.redis.service.RedisService;
import com.cloudpilot.common.redis.service.impl.RedissonLockServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.data.redis.connection.RedisConnectionFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class CloudRedisAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withBean(RedisConnectionFactory.class, () -> mock(RedisConnectionFactory.class))
            .withConfiguration(AutoConfigurations.of(CloudRedisAutoConfiguration.class));

    @Test
    void shouldRegisterRedisBeans() {
        contextRunner.run(context -> {
            assertThat(context).hasBean("redisTemplate");
            assertThat(context).hasBean("stringRedisTemplate");
            assertThat(context).hasSingleBean(RedisService.class);
            assertThat(context).hasSingleBean(RateLimiterAspect.class);
            assertThat(context).hasSingleBean(IdempotentAspect.class);
            assertThat(context).hasSingleBean(RedissonLockServiceImpl.class);
            assertThat(context).hasSingleBean(RedissonLockAspect.class);
        });
    }
}
