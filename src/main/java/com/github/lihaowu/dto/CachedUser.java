package com.github.lihaowu.dto;

import com.github.lihaowu.model.User;

import java.util.List;

/**
 * 用户认证缓存 DTO：Redis 中只存 JSON，不直接序列化 UserDetails / User，避免 @JsonIgnore 等序列化陷阱。
 * 包含角色码与权限码，密码为 BCrypt 哈希（非明文）。
 */
public record CachedUser(Long id,
                         String username,
                         String password,
                         String email,
                         Boolean enabled,
                         List<String> roleCodes,
                         List<String> permissionCodes) {

    public static CachedUser from(User user, List<String> roleCodes, List<String> permissionCodes) {
        return new CachedUser(user.getId(), user.getUsername(), user.getPassword(), user.getEmail(),
                user.getEnabled(),
                roleCodes == null ? List.of() : roleCodes,
                permissionCodes == null ? List.of() : permissionCodes);
    }

    public User toUser() {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setPassword(password);
        user.setEmail(email);
        user.setEnabled(enabled);
        return user;
    }
}
