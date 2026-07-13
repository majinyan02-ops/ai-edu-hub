package com.eduhub.common.config;

import com.eduhub.common.constants.Constant;
import com.eduhub.common.utils.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 配置 — 注册 UserContext 拦截器
 */
@Configuration
@ConditionalOnClass(WebMvcConfigurer.class)
public class MvcConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                                     Object handler) {
                // 从请求头读取 user-id 并设置到 ThreadLocal
                String userIdHeader = request.getHeader(Constant.USER_ID_HEADER);
                if (userIdHeader != null && !userIdHeader.isBlank()) {
                    UserContext.setUser(Long.valueOf(userIdHeader));
                }
                return true;
            }

            @Override
            public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                        Object handler, Exception ex) {
                // 请求结束后清除 ThreadLocal，防止内存泄漏
                UserContext.remove();
            }
        }).addPathPatterns("/**");
    }
}