package com.eduhub.common.exceptions;

import lombok.Getter;

/**
 * 通用异常基类
 */
@Getter
public class CommonException extends RuntimeException {

    private final int code;

    public CommonException(int code, String message) {
        super(message);
        this.code = code;
    }

    public CommonException(int code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }
}