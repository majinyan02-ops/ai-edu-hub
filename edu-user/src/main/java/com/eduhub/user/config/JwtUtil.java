package com.eduhub.user.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具类
 * 基于 jjwt 0.12.x 实现 Token 的签发和解析
 * 使用 HS256 对称加密算法，密钥通过配置文件注入
 */
@Component
@ConfigurationProperties(prefix = "tj.jwt")
public class JwtUtil {

    /** JWT 签名密钥，至少 256 位（用于 HS256） */
    private String secret;
    /** Token 过期时间，单位毫秒（默认 24 小时） */
    private long expiration;

    /**
     * 生成 JWT Token
     * @param userId 用户ID（存入 subject）
     * @param role   用户角色（存入 claim）
     * @return JWT Token 字符串
     */
    public String createToken(Long userId, String role) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("role", role)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)
                .compact();
    }

    /**
     * 解析 JWT Token，返回用户ID
     * @param token JWT Token 字符串
     * @return 用户ID
     */
    public Long parseToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return Long.parseLong(claims.getSubject());
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public void setExpiration(long expiration) {
        this.expiration = expiration;
    }
}
