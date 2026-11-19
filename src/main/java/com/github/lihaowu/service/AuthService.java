package com.github.lihaowu.service;

import com.github.lihaowu.dto.TokenResponse;

/**
 * 认证业务：登录签发 access/refresh 双令牌、刷新与登出。
 */
public interface AuthService {

    TokenResponse login(String username, String password);

    TokenResponse refresh(String refreshToken);

    void logout(String accessToken);
}
