package com.eduhub.common.annotations;

import java.lang.annotation.*;

/**
 * 标记在 Controller 方法上，表示不需要自动包装为 R
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface NoWrapper {
}