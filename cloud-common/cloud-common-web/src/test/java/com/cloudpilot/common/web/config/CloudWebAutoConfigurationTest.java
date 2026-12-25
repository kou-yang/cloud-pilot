package com.cloudpilot.common.web.config;

import com.cloudpilot.common.web.advice.GlobalResponseBodyAdvice;
import com.cloudpilot.common.web.aspect.RequestLogAspect;
import com.cloudpilot.common.web.filter.TraceIdFilter;
import com.cloudpilot.common.web.handler.GlobalExceptionHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.models.OpenAPI;
import lombok.Data;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.core.Ordered;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class CloudWebAutoConfigurationTest {

    private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(JacksonAutoConfiguration.class, CloudWebAutoConfiguration.class));

    @Test
    void shouldRegisterWebAutoConfigurationBeans() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(GlobalExceptionHandler.class);
            assertThat(context).hasSingleBean(GlobalResponseBodyAdvice.class);
            assertThat(context).hasSingleBean(RequestLogAspect.class);
            assertThat(context).hasSingleBean(OpenAPI.class);
            assertThat(context).hasBean("cloudJacksonCustomizer");
            assertThat(context.getBean("cloudJacksonCustomizer", Jackson2ObjectMapperBuilderCustomizer.class))
                    .isNotNull();
            assertThat(context).hasBean("traceIdFilterRegistration");
            FilterRegistrationBean<?> registration =
                    context.getBean("traceIdFilterRegistration", FilterRegistrationBean.class);
            assertThat(registration.getFilter()).isInstanceOf(TraceIdFilter.class);
            // 必须在 Micrometer Tracing 的 ServerHttpObservationFilter（HIGHEST_PRECEDENCE + 1）之后执行
            assertThat(registration.getOrder()).isEqualTo(Ordered.HIGHEST_PRECEDENCE + 2);
        });
    }

    @Test
    void shouldSerializeAndDeserializeDateTimeWithDefaultPattern() {
        contextRunner.run(context -> {
            ObjectMapper objectMapper = context.getBean(ObjectMapper.class);
            LocalDateTime time = LocalDateTime.of(2026, 12, 22, 10, 30, 0);

            assertThat(objectMapper.writeValueAsString(time)).isEqualTo("\"2026-12-22 10:30:00\"");
            assertThat(objectMapper.readValue("\"2026-12-22 10:30:00\"", LocalDateTime.class)).isEqualTo(time);
        });
    }

    @Test
    void shouldIgnoreUnknownPropertiesAndOmitNullFields() {
        contextRunner.run(context -> {
            ObjectMapper objectMapper = context.getBean(ObjectMapper.class);
            Sample sample = objectMapper.readValue("{\"name\":\"a\",\"unknown\":1}", Sample.class);
            assertThat(sample.getName()).isEqualTo("a");
            sample.setValue(null);

            assertThat(objectMapper.writeValueAsString(sample)).isEqualTo("{\"name\":\"a\"}");
        });
    }

    @Data
    static class Sample {

        private String name;

        private String value;
    }
}
