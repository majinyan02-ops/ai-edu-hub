package com.eduhub.common.annotations;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * 分布式锁注解，基于 Redisson
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Lock {

    /** 锁的 key，支持 SpEL 表达式 */
    String value();

    /** 等待获取锁的时间，默认 3 秒 */
    long waitTime() default 3;

    /** 锁持有时间，默认 30 秒 */
    long leaseTime() default 30;

    /** 时间单位 */
    TimeUnit timeUnit() default TimeUnit.SECONDS;
}