package com.eduhub.common.config;

import com.eduhub.common.annotations.NoWrapper;
import com.eduhub.common.domain.R;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.core.MethodParameter;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * 统一响应包装 — 当返回类型不是 R 且方法没有 @NoWrapper 时自动包装为 R.ok()
 */
@RestControllerAdvice
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class WrapperResponseBodyAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        // 返回类型已经是 R 则不包装
        if (returnType.getParameterType().equals(R.class)) {
            return false;
        }
        // 方法上有 @NoWrapper 注解则不包装
        if (returnType.hasMethodAnnotation(NoWrapper.class)) {
            return false;
        }
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        // String 类型特殊处理（StringHttpMessageConverter 不能直接写 R 对象）
        if (body instanceof String) {
            return body;
        }
        return R.ok(body);
    }
}