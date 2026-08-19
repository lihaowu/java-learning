package com.github.lihaowu.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

public class JwtUtil {

    // 密钥：请妥善保管，不要泄露；HS256 要求密钥长度至少 32 字节
    private static final String SECRET_KEY = "your_secret_key_your_secret_key_1234567890";

    // 由固定密钥字符串生成签名密钥（保证每次生成/校验使用同一个密钥）
    private static SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));
    }

    // 生成 Token
    public static String generateToken(String username, long expirationTime) {
        return Jwts.builder()
                .subject(username)                                                      // 主题：用户名
                .issuedAt(new Date())                                                   // 签发时间
                .expiration(new Date(System.currentTimeMillis() + expirationTime))      // 过期时间
                .signWith(getSigningKey(), Jwts.SIG.HS256)                              // 签名算法：HS256
                .compact();
    }

    // 验证 Token 并解析
    public static Claims validateToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())  // 设置验签密钥
                .build()
                .parseSignedClaims(token)     // 解析 Token
                .getPayload();                // 获取载荷部分
    }

    // 检查 Token 是否有效
    public static boolean isTokenValid(String token) {
        try {
            Claims claims = validateToken(token);
            return claims.getExpiration().after(new Date()); // 检查是否过期
        } catch (Exception e) {
            return false; // 解析失败或过期，则无效
        }
    }

    // 从 Token 中提取用户名
    public static String getUsernameFromToken(String token) {
        Claims claims = validateToken(token);
        return claims.getSubject(); // 获取主题（用户名）
    }
}