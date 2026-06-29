package com.eduhub.common.exceptions;

/**
 * 403 Forbidden
 */
public class ForbiddenException extends CommonException {
    public ForbiddenException(String message) {
        super(403, message);
    }
}