package com.eduhub.gateway.filter;

import com.eduhub.common.constants.Constant;
import com.eduhub.gateway.config.AuthProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AuthFilter implements GlobalFilter, Ordered {  //Ordered控制过滤器执行顺序，优先级通过getOrder()方法指定

    //白名名单路径，无需校验token
    private final AuthProperties authProperties;
    //Ant风格路径匹配器，支持*、**等通配符模式
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    //exchange请求响应上下文，包含请求对象、响应对象、属性等
    //chain过滤器链，用于调用下一个过滤器或目标服务
    //Mono是响应式编程的异步返回类型，表示操作完成但无返回值，用于处理异步操作
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        if (isExcludePath(path)) {
            return chain.filter(exchange);
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return unauthorized(exchange);
        }

        //移除Bearer "前缀，获取实际的token
        String token = authHeader.substring(7);
        try {
            String secret = "ai-edu-hub-jwt-secret-key-must-be-at-least-256-bits-long-for-hs256";
            SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            //获取Token中的主题字段(存储userId)
            String userId = claims.getSubject();
            //请求头注入机制、mutate是创建请求修改器（Builder模式），用于修改请求头、请求体等
            ServerHttpRequest mutatedRequest = request.mutate()
                    .header(Constant.USER_ID_HEADER, userId)
                    .build();
            return chain.filter(exchange.mutate().request(mutatedRequest).build());
        } catch (Exception e) {
            return unauthorized(exchange);
        }
    }

    private boolean isExcludePath(String path) {
        List<String> excludePaths = authProperties.getExcludePaths();
        if (excludePaths == null || excludePaths.isEmpty()) {
            return false;
        }
        for (String pattern : excludePaths) {
            if (pathMatcher.match(pattern, path)) {
                return true;
            }
        }
        return false;
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String body = "{\"code\":401,\"msg\":\"未登录或 Token 已过期\",\"data\":null}";
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));   //将字符串转为DataBuffer（响应式字节缓冲区）
        return response.writeWith(Mono.just(buffer));  //将单个DataBuffer包装成Mono<DataBuffer>，并返回给响应
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
