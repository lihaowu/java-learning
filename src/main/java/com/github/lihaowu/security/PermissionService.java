package com.github.lihaowu.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * 自定义权限校验 Bean（SpEL 中通过 @ss 引用）：
 * <pre>
 *   {@code @PreAuthorize("@ss.hasPermi('user:list')")}
 *   {@code @PreAuthorize("@ss.hasAnyPermi('user:list','user:query')")}
 *   {@code @PreAuthorize("@ss.isAdmin()")}
 * </pre>
 * 权限数据来自当前认证主体 {@link LoginUser}（角色码 + 权限码），不额外查库。
 */
@Component("ss")
public class PermissionService {

    /**
     * 是否拥有指定权限码，如 user:list。
     */
    public boolean hasPermi(String permission) {
        if (permission == null || permission.isBlank()) {
            return false;
        }
        LoginUser loginUser = currentLoginUser();
        if (loginUser == null) {
            return false;
        }
        return loginUser.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(permission::equals);
    }

    /**
     * 是否拥有任意一个权限码。
     */
    public boolean hasAnyPermi(String... permissions) {
        if (permissions == null || permissions.length == 0) {
            return false;
        }
        return Arrays.stream(permissions).anyMatch(this::hasPermi);
    }

    /**
     * 是否为管理员（ROLE_ADMIN）。
     */
    public boolean isAdmin() {
        LoginUser loginUser = currentLoginUser();
        if (loginUser == null) {
            return false;
        }
        return loginUser.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }

    private LoginUser currentLoginUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser loginUser)) {
            return null;
        }
        return loginUser;
    }
}
