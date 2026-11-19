package com.github.lihaowu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "登录/刷新返回的令牌信息")
public class TokenResponse {

    @Schema(description = "访问令牌，请求时放在 Authorization: Bearer <token>")
    private String accessToken;

    @Schema(description = "刷新令牌，用于 /auth/refresh 换取新令牌")
    private String refreshToken;

    @Schema(description = "令牌类型", example = "Bearer")
    private String tokenType;

    @Schema(description = "访问令牌有效期（秒）")
    private Long expiresInSeconds;
}
