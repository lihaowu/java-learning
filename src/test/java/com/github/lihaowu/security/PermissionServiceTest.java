package com.github.lihaowu.security;

import com.github.lihaowu.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PermissionServiceTest {

    private final PermissionService permissionService = new PermissionService();

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void hasPermiAndHasAnyPermi() {
        login("user", List.of("ROLE_USER", "user:info", "user:query"));

        assertThat(permissionService.hasPermi("user:info")).isTrue();
        assertThat(permissionService.hasPermi("user:list")).isFalse();
        assertThat(permissionService.hasAnyPermi("user:list", "user:query")).isTrue();
        assertThat(permissionService.hasAnyPermi("user:list", "user:vip")).isFalse();
        assertThat(permissionService.isAdmin()).isFalse();
    }

    @Test
    void adminRole() {
        login("admin", List.of("ROLE_ADMIN", "user:info", "user:list", "user:query", "user:vip"));

        assertThat(permissionService.isAdmin()).isTrue();
        assertThat(permissionService.hasPermi("user:list")).isTrue();
        assertThat(permissionService.hasPermi("unknown:perm")).isFalse();
    }

    @Test
    void anonymousDenied() {
        SecurityContextHolder.clearContext();

        assertThat(permissionService.hasPermi("user:info")).isFalse();
        assertThat(permissionService.hasAnyPermi("user:info")).isFalse();
        assertThat(permissionService.isAdmin()).isFalse();
    }

    private void login(String username, List<String> authorities) {
        User user = new User();
        user.setUsername(username);
        user.setEnabled(true);
        LoginUser loginUser = new LoginUser(user, authorities);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities()));
    }
}
