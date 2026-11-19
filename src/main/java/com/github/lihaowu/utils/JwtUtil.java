package com.github.lihaowu.utils;

import com.github.lihaowu.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import java.util.UUID;

/**
 * JWT 工具：签发 access/refresh 双令牌，并解析校验。
 * <p>Claims 约定：sub=用户名、jti=唯一标识（用于登出黑名单）、type=access|refresh。</p>
 */
@Component
public class JwtUtil {

    public static final String CLAIM_TYPE = "type";
    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_REFRESH = "refresh";

    private final SecretKey signingKey;
    private final long accessTokenTtlMillis;
    private final long refreshTokenTtlMillis;

    public JwtUtil(JwtProperties properties) {
        this.signingKey = Keys.hmacShaKeyFor(properties.getSecret().getBytes(StandardCharsets.UTF_8));
        this.accessTokenTtlMillis = Duration.ofMinutes(properties.getAccessTokenExpireMinutes()).toMillis();
        this.refreshTokenTtlMillis = Duration.ofDays(properties.getRefreshTokenExpireDays()).toMillis();
    }

    public String generateAccessToken(String username) {
        return generate(username, TYPE_ACCESS, accessTokenTtlMillis);
    }

    public String generateRefreshToken(String username) {
        return generate(username, TYPE_REFRESH, refreshTokenTtlMillis);
    }

    private String generate(String username, String type, long ttlMillis) {
        Date now = new Date();
        return Jwts.builder()
                .subject(username)
                .id(UUID.randomUUID().toString())
                .claim(CLAIM_TYPE, type)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + ttlMillis))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    /**
     * 解析并校验签名/过期时间，失败抛出 JwtException。
     */
    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long getAccessTokenTtlSeconds() {
        return accessTokenTtlMillis / 1000;
    }
}
