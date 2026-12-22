package com.cloudpilot.common.redis.config;

import com.cloudpilot.common.base.context.UserContext;
import com.cloudpilot.common.redis.aspect.IdempotentAspect;
import com.cloudpilot.common.redis.aspect.RateLimiterAspect;
import com.cloudpilot.common.redis.aspect.RedissonLockAspect;
import com.cloudpilot.common.redis.service.RedisService;
import com.cloudpilot.common.redis.service.impl.RedissonLockServiceImpl;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis 公共模块自动装配
 */
@AutoConfiguration(before = RedisAutoConfiguration.class)
@ConditionalOnClass({RedisTemplate.class, RedisConnectionFactory.class})
public class CloudRedisAutoConfiguration {

    private static final String ALLOWED_TYPE_PACKAGE = "com.cloudpilot";
    private static final String JAVA_UTIL_PACKAGE = "java.util";
    private static final String JAVA_TIME_PACKAGE = "java.time";

    @Bean
    @ConditionalOnMissingBean(name = "redisTemplate")
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        GenericJackson2JsonRedisSerializer jsonSerializer = buildSerializer();
        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);
        template.afterPropertiesSet();
        return template;
    }

    @Bean
    @ConditionalOnMissingBean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory connectionFactory) {
        return new StringRedisTemplate(connectionFactory);
    }

    @Bean
    @ConditionalOnMissingBean
    public RedisService redisService(RedisTemplate<String, Object> redisTemplate) {
        return new RedisService(redisTemplate);
    }

    @Bean
    @ConditionalOnMissingBean
    public RateLimiterAspect rateLimiterAspect(StringRedisTemplate stringRedisTemplate,
                                               ObjectProvider<UserContext> userContextProvider) {
        return new RateLimiterAspect(stringRedisTemplate, userContextProvider);
    }

    @Bean
    @ConditionalOnMissingBean
    public IdempotentAspect idempotentAspect(RedisService redisService) {
        return new IdempotentAspect(redisService);
    }

    @Bean
    @ConditionalOnMissingBean
    public RedissonLockServiceImpl redissonLockService(ObjectProvider<RedissonClient> redissonClientProvider) {
        return new RedissonLockServiceImpl(redissonClientProvider);
    }

    @Bean
    @ConditionalOnMissingBean
    public RedissonLockAspect redissonLockAspect(RedissonLockServiceImpl redissonLockService) {
        return new RedissonLockAspect(redissonLockService);
    }

    static GenericJackson2JsonRedisSerializer buildSerializer() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.activateDefaultTyping(
                BasicPolymorphicTypeValidator.builder()
                        .allowIfSubType(ALLOWED_TYPE_PACKAGE)
                        .allowIfSubType(JAVA_UTIL_PACKAGE)
                        .allowIfSubType(JAVA_TIME_PACKAGE)
                        .build(),
                ObjectMapper.DefaultTyping.NON_FINAL,
                JsonTypeInfo.As.PROPERTY);
        return new GenericJackson2JsonRedisSerializer(objectMapper);
    }
}
