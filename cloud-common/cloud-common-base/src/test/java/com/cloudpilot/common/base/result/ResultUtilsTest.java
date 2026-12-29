package com.cloudpilot.common.base.result;

import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.base.exception.ErrorEnum;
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

    @Test
    void shouldSupportCustomErrorEnumImplementations() {
        Result<Void> result = ResultUtils.error(CustomErrorEnum.BIZ_FAILED);
        assertThat(result.getCode()).isEqualTo(41001);
        assertThat(result.getMessage()).isEqualTo("业务失败");

        Result<Void> customMessage = ResultUtils.error(CustomErrorEnum.BIZ_FAILED, "自定义消息");
        assertThat(customMessage.getCode()).isEqualTo(41001);
        assertThat(customMessage.getMessage()).isEqualTo("自定义消息");

        BusinessException exception = new BusinessException(CustomErrorEnum.BIZ_FAILED);
        assertThat(exception.getCode()).isEqualTo(41001);
        assertThat(exception.getMessage()).isEqualTo("业务失败");
    }

    private enum CustomErrorEnum implements ErrorEnum {

        BIZ_FAILED(41001, "业务失败");

        private final int code;

        private final String message;

        CustomErrorEnum(int code, String message) {
            this.code = code;
            this.message = message;
        }

        @Override
        public int getCode() {
            return code;
        }

        @Override
        public String getMessage() {
            return message;
        }
    }
}
