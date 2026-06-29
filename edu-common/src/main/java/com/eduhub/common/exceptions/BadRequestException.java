package com.eduhub.common.exceptions;

/**
 * 400 Bad Request
 */
public class BadRequestException extends CommonException {
    public BadRequestException(String message) {
        super(400, message);
    }
}