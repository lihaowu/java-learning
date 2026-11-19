package com.github.lihaowu.service.impl;

import com.github.lihaowu.common.ErrorCode;
import com.github.lihaowu.dto.TokenResponse;
import com.github.lihaowu.exception.BusinessException;
import com.github.lihaowu.service.AuthService;
import com.github.lihaowu.service.TokenBlacklistService;
import com.github.lihaowu.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/**
 * 认证业务实现：登录走 Spring Security 的 AuthenticationManager（BCrypt 校验），
 * 签发 access/refresh 双令牌；刷新与登出基于 jti 黑名单。
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;
    private final TokenBlacklistService tokenBlacklistService;

    public AuthServiceImpl(AuthenticationManager authenticationManager,
                           UserDetailsService userDetailsService,
                           JwtUtil jwtUtil,
                           TokenBlacklistService tokenBlacklistService) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    @Override
    public TokenResponse login(String username, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        return issueTokens(authentication.getName());
    }

    @Override
    public TokenResponse refresh(String refreshToken) {
        Claims claims = parseOrThrow(refreshToken, "refresh token 无效或已过期");
        if (!JwtUtil.TYPE_REFRESH.equals(claims.get(JwtUtil.CLAIM_TYPE))) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "仅 refresh token 可用于刷新");
        }
        if (tokenBlacklistService.isBlacklisted(claims.getId())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "refresh token 已失效");
        }
        // 确认用户仍然存在且未禁用
        UserDetails userDetails = userDetailsService.loadUserByUsername(claims.getSubject());
        if (!userDetails.isEnabled()) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "用户已被禁用");
        }
        tokenBlacklistService.blacklist(claims.getId(), remainingTtl(claims));
        return issueTokens(userDetails.getUsername());
    }

    @Override
    public void logout(String accessToken) {
        if (accessToken == null || accessToken.isBlank()) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "缺少 Authorization 头");
        }
        Claims claims = parseOrThrow(accessToken, "access token 无效或已过期");
        if (!JwtUtil.TYPE_ACCESS.equals(claims.get(JwtUtil.CLAIM_TYPE))) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "仅 access token 可用于登出");
        }
        tokenBlacklistService.blacklist(claims.getId(), remainingTtl(claims));
    }

    private TokenResponse issueTokens(String username) {
        return new TokenResponse(
                jwtUtil.generateAccessToken(username),
                jwtUtil.generateRefreshToken(username),
                "Bearer",
                jwtUtil.getAccessTokenTtlSeconds());
    }

    private Claims parseOrThrow(String token, String message) {
        try {
            return jwtUtil.parse(token);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, message);
        }
    }

    private Duration remainingTtl(Claims claims) {
        Duration ttl = Duration.between(Instant.now(), claims.getExpiration().toInstant());
        return ttl.isNegative() ? Duration.ZERO : ttl;
    }
}
