package com.github.lihaowu.security;

import com.github.lihaowu.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * 认证主体：包装数据库实体 {@link User} 与权限列表，作为 Spring Security 的 UserDetails 使用。
 * <p>权限列表同时包含角色码（ROLE_*，供 hasRole 使用）和权限码（如 user:list，供 hasAuthority 使用）。</p>
 */
public class LoginUser implements UserDetails {

    private final User user;

    private final List<GrantedAuthority> authorities;

    public LoginUser(User user, List<String> authorityCodes) {
        this.user = user;
        this.authorities = authorityCodes == null ? List.of() : authorityCodes.stream()
                .<GrantedAuthority>map(SimpleGrantedAuthority::new)
                .toList();
    }

    /**
     * 业务侧可从这里拿到完整用户信息（id、email 等，缓存命中时可能只有认证所需字段）。
     */
    public User getUser() {
        return user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return Boolean.TRUE.equals(user.getEnabled());
    }
}
