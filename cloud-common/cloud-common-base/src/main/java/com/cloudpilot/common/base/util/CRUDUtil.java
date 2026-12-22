package com.cloudpilot.common.base.util;

import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;

/**
 * CRUD 结果校验工具类
 */
public class CRUDUtil {

    /**
     * 校验所有条件是否均为 true，若任一为 false，则抛出指定异常
     */
    public static void validateSuccess(RuntimeException exception, boolean... flags) {
        for (boolean flag : flags) {
            if (!flag) {
                throw exception;
            }
        }
    }

    public static void validateSaveSuccess(boolean... flags) {
        validateSuccess(new BusinessException(CommonErrorEnum.SAVE_ERROR), flags);
    }

    public static void validateUpdateSuccess(boolean... flags) {
        validateSuccess(new BusinessException(CommonErrorEnum.UPDATE_ERROR), flags);
    }

    public static void validateDeleteSuccess(boolean... flags) {
        validateSuccess(new BusinessException(CommonErrorEnum.DELETE_ERROR), flags);
    }
}
