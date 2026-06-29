package com.eduhub.api.config;

import com.eduhub.common.constants.Constant;
import com.eduhub.common.utils.UserContext;
import feign.Logger;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Feign 默认配置 — 日志级别 + 请求拦截器传递 user-id
 */
@Configuration
public class DefaultFeignConfig {

    /**
     * Feign 日志级别：BASIC 记录请求方法和 URL、响应状态码、执行时间
     */
    @Bean
    public Logger.Level feignLoggerLevel() {
        return Logger.Level.BASIC;
    }

    /**
     * 请求拦截器：自动传递 user-id 请求头给下游服务
     */
    @Bean
    public RequestInterceptor requestInterceptor() {
        return template -> {
            Long userId = UserContext.getUser();
            if (userId != null) {
                template.header(Constant.USER_ID_HEADER, userId.toString());
            }
        };
    }
}