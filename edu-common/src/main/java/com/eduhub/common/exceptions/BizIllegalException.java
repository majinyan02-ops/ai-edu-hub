package com.eduhub.common.exceptions;

/**
 * 500 业务逻辑异常
 */
public class BizIllegalException extends CommonException {
    public BizIllegalException(String message) {
        super(500, message);
    }
}