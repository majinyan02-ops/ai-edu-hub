package com.eduhub.common.annotations;

import java.lang.annotation.*;

/**
 * 接口幂等注解
 * 标记在 Controller 方法上，防止重复提交
 * 基于 Redis 实现，请求头携带 X-Idempotent-Token
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {

    /** 过期时间（秒），默认 30 分钟 */
    long expireSeconds() default 1800;

    /** 提示信息 */
    String message() default "请勿重复提交";
}
