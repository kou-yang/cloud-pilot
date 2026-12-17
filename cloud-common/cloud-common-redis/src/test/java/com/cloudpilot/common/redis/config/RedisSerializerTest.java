package com.cloudpilot.common.redis.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;

import java.time.LocalDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class RedisSerializerTest {

    @Test
    void shouldRoundTripPojoWithJavaTimeAndCollections() {
        GenericJackson2JsonRedisSerializer serializer = CloudRedisAutoConfiguration.buildSerializer();
        TestData data = new TestData("u1", Set.of("user:save"), LocalDateTime.of(2026, 1, 1, 12, 0));

        byte[] bytes = serializer.serialize(data);
        Object result = serializer.deserialize(bytes);

        assertThat(result).isInstanceOf(TestData.class);
        TestData restored = (TestData) result;
        assertThat(restored.getName()).isEqualTo("u1");
        assertThat(restored.getPermissions()).containsExactly("user:save");
        assertThat(restored.getCreateTime()).isEqualTo(data.getCreateTime());
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    static class TestData {
        private String name;
        private Set<String> permissions;
        private LocalDateTime createTime;
    }
}
