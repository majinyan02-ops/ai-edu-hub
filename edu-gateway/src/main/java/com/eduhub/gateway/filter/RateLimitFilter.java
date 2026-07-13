package com.eduhub.gateway.filter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 网关限流过滤器
 * 基于 Redis + 滑动窗口算法，按 IP 维度限流
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitFilter implements GlobalFilter, Ordered {

    private final ReactiveStringRedisTemplate redisTemplate;

    /** 每分钟最大请求数 */
    private static final long MAX_REQUESTS_PER_MINUTE = 100;

    /** AI 聊天接口更严格的限流（LLM 资源昂贵） */
    private static final long MAX_CHAT_REQUESTS_PER_MINUTE = 10;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        String clientIp = getClientIp(request);

        // 根据路径选择限流阈值
        long maxRequests = path.startsWith("/chat") ? MAX_CHAT_REQUESTS_PER_MINUTE : MAX_REQUESTS_PER_MINUTE;
        String limitKey = "rate_limit:" + clientIp + ":" + (path.startsWith("/chat") ? "chat" : "global");

        return redisTemplate.opsForValue().increment(limitKey)
                .flatMap(count -> {
                    if (count == 1) {
                        // 首次请求，设置过期时间 1 分钟
                        return redisTemplate.expire(limitKey, Duration.ofMinutes(1))
                                .thenReturn(count);
                    }
                    return Mono.just(count);
                })
                .flatMap(count -> {
                    if (count > maxRequests) {
                        log.warn("请求限流: ip={}, path={}, count={}", clientIp, path, count);
                        return tooManyRequests(exchange);
                    }
                    return chain.filter(exchange);
                });
    }

    /**
     * 获取客户端真实 IP
     * 优先从 X-Forwarded-For 获取（经过代理时）
     */
    private String getClientIp(ServerHttpRequest request) {
        String ip = request.getHeaders().getFirst("X-Forwarded-For");
        if (ip != null && !ip.isBlank()) {
            return ip.split(",")[0].trim();
        }
        InetSocketAddress remoteAddress = request.getRemoteAddress();
        return remoteAddress != null ? remoteAddress.getAddress().getHostAddress() : "unknown";
    }

    /**
     * 返回 429 Too Many Requests
     */
    private Mono<Void> tooManyRequests(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String body = "{\"code\":429,\"msg\":\"请求过于频繁，请稍后再试\",\"data\":null}";
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        // 在 AuthFilter 之前执行（限流优先于鉴权）
        return -200;
    }
}
