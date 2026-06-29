package com.eduhub.common.utils;

/**
 * 用户上下文 — ThreadLocal 存储当前登录用户 ID
 */
public class UserContext {

    private static final ThreadLocal<Long> USER_THREAD_LOCAL = new ThreadLocal<>();

    public static void setUser(Long userId) {
        USER_THREAD_LOCAL.set(userId);
    }

    public static Long getUser() {
        return USER_THREAD_LOCAL.get();
    }

    public static void remove() {
        USER_THREAD_LOCAL.remove();
    }
}