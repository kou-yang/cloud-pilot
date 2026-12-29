package com.cloudpilot.common.base.exception;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CommonErrorEnumTest {

    @Test
    void shouldHaveUniqueCodesAndNonBlankMessages() {
        Set<Integer> codes = new HashSet<>();
        for (CommonErrorEnum value : CommonErrorEnum.values()) {
            assertThat(codes.add(value.getCode())).as("错误码重复: %s", value.getCode()).isTrue();
            assertThat(value.getCode()).isPositive();
            assertThat(value.getMessage()).isNotBlank();
        }
    }
}
