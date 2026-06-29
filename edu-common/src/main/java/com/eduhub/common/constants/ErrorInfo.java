package com.eduhub.common.constants;

/**
 * 错误码常量
 */
public class ErrorInfo {

    /** 通用错误 */
    public static final int ERROR_GENERAL = 500;
    public static final String MSG_GENERAL = "服务器内部错误";

    /** 参数错误 */
    public static final int ERROR_BAD_REQUEST = 400;
    public static final String MSG_BAD_REQUEST = "请求参数错误";

    /** 未授权 */
    public static final int ERROR_UNAUTHORIZED = 401;
    public static final String MSG_UNAUTHORIZED = "未登录或 Token 已过期";

    /** 无权限 */
    public static final int ERROR_FORBIDDEN = 403;
    public static final String MSG_FORBIDDEN = "无访问权限";

    /** 用户名已存在 */
    public static final int ERROR_USERNAME_EXISTS = 1001;
    public static final String MSG_USERNAME_EXISTS = "用户名已存在";

    /** 用户名或密码错误 */
    public static final int ERROR_LOGIN_FAILED = 1002;
    public static final String MSG_LOGIN_FAILED = "用户名或密码错误";

    /** 余额不足 */
    public static final int ERROR_BALANCE_NOT_ENOUGH = 1003;
    public static final String MSG_BALANCE_NOT_ENOUGH = "账户余额不足";

    /** 库存不足 */
    public static final int ERROR_STOCK_NOT_ENOUGH = 2001;
    public static final String MSG_STOCK_NOT_ENOUGH = "课程库存不足";

    /** 课程不存在 */
    public static final int ERROR_COURSE_NOT_FOUND = 2002;
    public static final String MSG_COURSE_NOT_FOUND = "课程不存在";

    /** 订单不存在 */
    public static final int ERROR_ORDER_NOT_FOUND = 3001;
    public static final String MSG_ORDER_NOT_FOUND = "订单不存在";

    /** 订单状态异常 */
    public static final int ERROR_ORDER_STATUS = 3002;
    public static final String MSG_ORDER_STATUS = "订单状态异常";
}