package com.eduhub.common.exceptions;

/**
 * 401 Unauthorized
 */
public class UnauthorizedException extends CommonException {
    public UnauthorizedException(String message) {
        super(401, message);
    }
}