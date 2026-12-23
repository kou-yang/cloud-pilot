package com.cloudpilot.common.log.config;

import com.cloudpilot.common.log.aspect.SysLogAspect;
import com.cloudpilot.common.log.reporter.SysLogReporter;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class CloudLogAutoConfigurationTest {

    private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(CloudLogAutoConfiguration.class))
            .withBean(SysLogReporter.class, () -> mock(SysLogReporter.class));

    @Test
    void shouldRegisterSysLogAspectAndExecutor() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(SysLogAspect.class);
            assertThat(context).hasBean("sysLogExecutor");
        });
    }
}
