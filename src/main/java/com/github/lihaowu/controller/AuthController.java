package com.github.lihaowu.controller;

import com.github.lihaowu.common.ResponseResult;
import com.github.lihaowu.dto.LoginDto;
import com.github.lihaowu.dto.RefreshRequest;
import com.github.lihaowu.dto.TokenResponse;
import com.github.lihaowu.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口：登录、刷新令牌、登出。
 */
@Tag(name = "认证", description = "登录、刷新与登出")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "登录", description = "校验用户名密码，返回 accessToken 与 refreshToken")
    @PostMapping("/login")
    public ResponseResult<TokenResponse> login(@Valid @RequestBody LoginDto loginDto) {
        return ResponseResult.success(authService.login(loginDto.getUsername(), loginDto.getPassword()));
    }

    @Operation(summary = "刷新令牌", description = "用 refreshToken 换取新的 accessToken/refreshToken（旧 refresh 失效）")
    @PostMapping("/refresh")
    public ResponseResult<TokenResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return ResponseResult.success(authService.refresh(request.getRefreshToken()));
    }

    @Operation(summary = "登出", description = "将当前 accessToken 加入黑名单")
    @PostMapping("/logout")
    public ResponseResult<Void> logout(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = authorization != null && authorization.startsWith("Bearer ")
                ? authorization.substring(7)
                : null;
        authService.logout(token);
        return ResponseResult.success();
    }
}
