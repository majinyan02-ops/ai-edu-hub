package com.eduhub.common.config;

import com.eduhub.common.annotations.Idempotent;
import com.eduhub.common.exceptions.BizIllegalException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.concurrent.TimeUnit;

/**
 * 幂等注解 AOP 切面
 * 从请求头获取 X-Idempotent-Token，校验并删除 Redis 中的 Token
 */
@Aspect
@Component
@RequiredArgsConstructor
@ConditionalOnClass(StringRedisTemplate.class)
public class IdempotentAspect {

    private final StringRedisTemplate redisTemplate;

    private static final String IDEMPOTENT_PREFIX = "idempotent:";

    @Around("@annotation(com.eduhub.common.annotations.Idempotent)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取 HTTP 请求
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return joinPoint.proceed();
        }
        HttpServletRequest request = attributes.getRequest();

        // 获取幂等 Token
        String token = request.getHeader("X-Idempotent-Token");
        if (token == null || token.isBlank()) {
            throw new BizIllegalException("缺少幂等 Token");
        }

        // 获取注解参数
        Idempotent idempotent = joinPoint.getTarget().getClass()
                .getMethod(joinPoint.getSignature().getName(),
                        ((org.aspectj.lang.reflect.MethodSignature) joinPoint.getSignature()).getParameterTypes())
                .getAnnotation(Idempotent.class);

        // 尝试删除 Redis 中的 Token（原子操作）
        Boolean deleted = redisTemplate.delete(IDEMPOTENT_PREFIX + token);
        if (!deleted) {
            throw new BizIllegalException(idempotent != null ? idempotent.message() : "请勿重复提交");
        }

        return joinPoint.proceed();
    }
}
