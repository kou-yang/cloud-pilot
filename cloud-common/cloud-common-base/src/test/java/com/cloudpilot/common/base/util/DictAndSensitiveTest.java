package com.cloudpilot.common.base.util;

import com.cloudpilot.common.base.util.dict.Dict;
import com.cloudpilot.common.base.util.sensitive.Sensitive;
import com.cloudpilot.common.base.util.sensitive.SensitiveStrategy;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class DictAndSensitiveTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldAppendDictNameAndMaskSensitiveField() throws Exception {
        Sample sample = new Sample("1", "13800138000");

        JsonNode json = objectMapper.readTree(objectMapper.writeValueAsString(sample));

        assertThat(json.get("status").asText()).isEqualTo("1");
        assertThat(json.get("statusName").asText()).isEqualTo("启用");
        assertThat(json.get("phone").asText()).isEqualTo("138****8000");
    }

    @Getter
    @AllArgsConstructor
    public enum Status {

        ENABLED("1", "启用"),
        DISABLED("0", "禁用");

        private final String code;
        private final String value;
    }

    @Data
    static class Sample {

        @Dict(enumClass = Status.class)
        private final String status;

        @Sensitive(strategy = SensitiveStrategy.PHONE)
        private final String phone;
    }
}
