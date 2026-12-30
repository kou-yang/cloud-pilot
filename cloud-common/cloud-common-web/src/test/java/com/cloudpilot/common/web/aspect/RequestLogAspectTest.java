package com.cloudpilot.common.web.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RequestLogAspectTest {

    private final RequestLogAspect aspect = new RequestLogAspect(new ObjectMapper());

    @Test
    void shouldPrintRawJsonBodyWithSensitiveFieldsMasked() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("account", "alice");
        body.put("password", "p@ss");
        ProceedingJoinPoint joinPoint = joinPoint(new String[]{"dto"}, new Object[]{body});

        String args = aspect.formatArgs(joinPoint, "application/json");

        assertThat(args)
                .contains("\"account\":\"alice\"")
                .contains("\"password\":\"******\"")
                .doesNotContain("p@ss")
                .doesNotContain("\"dto\"");
    }

    @Test
    void shouldLeaveArgsEmptyWhenParamsAreInUrl() {
        ProceedingJoinPoint joinPoint = joinPoint(new String[]{"id"}, new Object[]{"1"});

        assertThat(aspect.formatArgs(joinPoint, null)).isEmpty();
    }

    @Test
    void shouldPrintFixedMarkerForFileUpload() {
        ProceedingJoinPoint joinPoint = joinPoint(new String[]{"file"}, new Object[]{mock(MultipartFile.class)});

        assertThat(aspect.formatArgs(joinPoint, "multipart/form-data")).isEqualTo("[file]");
    }

    @Test
    void shouldAppendQueryStringToUrl() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/system/user/page");
        request.setQueryString("pageNum=1&pageSize=10");

        assertThat(aspect.buildUrl(request)).isEqualTo("/system/user/page?pageNum=1&pageSize=10");
    }

    private ProceedingJoinPoint joinPoint(String[] names, Object[] args) {
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        MethodSignature signature = mock(MethodSignature.class);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getParameterNames()).thenReturn(names);
        when(joinPoint.getArgs()).thenReturn(args);
        return joinPoint;
    }
}
