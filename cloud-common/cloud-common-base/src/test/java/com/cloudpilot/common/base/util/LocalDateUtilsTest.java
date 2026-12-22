package com.cloudpilot.common.base.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class LocalDateUtilsTest {

    private final LocalDateTime time = LocalDateTime.of(2026, 12, 22, 10, 30, 0);

    @Test
    void shouldConvertEpochSecondAndMillis() {
        long epochSecond = LocalDateUtils.toEpochSecond(time);
        long epochMilli = LocalDateUtils.toEpochMilli(time);

        assertThat(String.valueOf(epochSecond)).hasSize(10);
        assertThat(LocalDateUtils.toLocalDateTime(epochSecond)).isEqualTo(time);
        assertThat(LocalDateUtils.toLocalDate(epochSecond)).isEqualTo(time.toLocalDate());
        assertThat(LocalDateUtils.toLocalDateTime(epochMilli)).isEqualTo(time);
        assertThat(LocalDateUtils.toLocalDate(epochMilli)).isEqualTo(time.toLocalDate());
    }

    @Test
    void shouldGetWeekAndMonthBoundaries() {
        LocalDate date = LocalDate.of(2026, 12, 22);

        assertThat(LocalDateUtils.getFirstDayOfWeek(date)).isEqualTo(LocalDate.of(2026, 12, 21));
        assertThat(LocalDateUtils.getLastDayOfWeek(date)).isEqualTo(LocalDate.of(2026, 12, 27));
        assertThat(LocalDateUtils.getFirstDayOfMonth(date)).isEqualTo(LocalDate.of(2026, 12, 1));
        assertThat(LocalDateUtils.getLastDayOfMonth(date)).isEqualTo(LocalDate.of(2026, 12, 31));
    }
}
