package com.github.lihaowu.dto;

import java.util.List;

/**
 * 用户认证缓存 DTO：只放认证/授权所需字段，密码为 BCrypt 哈希（非明文）。
 * 使用 Redis 短 TTL 缓存，减少 JWT 过滤器每请求查库的开销。
 */
public record CachedUser(String username, String password, boolean enabled, List<String> roleCodes) {
}
