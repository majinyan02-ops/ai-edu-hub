package com.eduhub.common.utils;

import com.eduhub.common.exceptions.BizIllegalException;

/**
 * 断言工具
 */
public class AssertUtils {

    public static void assertNotNull(Object obj, String msg) {
        if (obj == null) {
            throw new BizIllegalException(msg);
        }
    }

    public static void assertTrue(boolean condition, String msg) {
        if (!condition) {
            throw new BizIllegalException(msg);
        }
    }

    public static void assertNotEmpty(String str, String msg) {
        if (str == null || str.isBlank()) {
            throw new BizIllegalException(msg);
        }
    }
}