package com.cloudpilot.common.base.result;

import com.cloudpilot.common.base.exception.CommonErrorEnum;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ResultUtilsTest {

    @Test
    void shouldReturnSuccessResult() {
        Result<String> result = ResultUtils.success("data");
        assertThat(result.getCode()).isEqualTo(CommonErrorEnum.SUCCESS.getCode());
        assertThat(result.getMessage()).isEqualTo(CommonErrorEnum.SUCCESS.getMessage());
        assertThat(result.getData()).isEqualTo("data");
    }

    @Test
    void shouldReturnErrorResultWithEnum() {
        Result<Void> result = ResultUtils.error(CommonErrorEnum.PARAMS_ERROR);
        assertThat(result.getCode()).isEqualTo(40006);
        assertThat(result.getMessage()).isEqualTo("请求参数错误");
        assertThat(result.getData()).isNull();
    }

    @Test
    void shouldReturnErrorResultWithCustomMessage() {
        Result<Void> result = ResultUtils.error(CommonErrorEnum.PARAMS_ERROR, "账号不能为空");
        assertThat(result.getCode()).isEqualTo(40006);
        assertThat(result.getMessage()).isEqualTo("账号不能为空");
    }

    @Test
    void shouldChooseResultBySuccessFlag() {
        assertThat(ResultUtils.ofSuccess(true, CommonErrorEnum.SYSTEM_ERROR).getCode()).isEqualTo(200);
        assertThat(ResultUtils.ofSuccess(false, CommonErrorEnum.SYSTEM_ERROR).getCode()).isEqualTo(500);
    }
}
