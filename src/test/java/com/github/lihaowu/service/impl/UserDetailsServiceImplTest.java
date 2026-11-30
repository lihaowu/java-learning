package com.github.lihaowu.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.lihaowu.dao.UserDao;
import com.github.lihaowu.model.User;
import com.github.lihaowu.security.LoginUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 验证用户详情的 Redis 短 TTL 缓存行为（无需真实 Redis）。
 */
@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {

    @Mock
    private UserDao userDao;

    @Mock
    private StringRedisTemplate redis;

    @Mock
    private ValueOperations<String, String> valueOps;

    private UserDetailsServiceImpl service;

    @BeforeEach
    void setUp() {
        when(redis.opsForValue()).thenReturn(valueOps);
        service = new UserDetailsServiceImpl(userDao, redis, new ObjectMapper(), 60);
    }

    @Test
    void secondLoadUsesRedisCacheInsteadOfDatabase() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setUsername("demo");
        user.setPassword("$2a$10$hash");
        user.setEmail("demo@example.com");
        user.setEnabled(true);
        when(userDao.selectByUsername("demo")).thenReturn(user);
        when(userDao.selectRoleCodesByUsername("demo")).thenReturn(List.of("ROLE_USER"));
        when(userDao.selectPermissionCodesByUsername("demo")).thenReturn(List.of("user:info", "user:query"));

        // 第一次：缓存未命中 -> 查库，并写入缓存
        UserDetails first = service.loadUserByUsername("demo");
        assertThat(first).isInstanceOf(LoginUser.class);
        assertThat(((LoginUser) first).getUser().getUsername()).isEqualTo("demo");

        ArgumentCaptor<String> jsonCaptor = ArgumentCaptor.forClass(String.class);
        verify(valueOps).set(eq("auth:user:demo"), jsonCaptor.capture(), any(Duration.class));
        String cachedJson = jsonCaptor.getValue();

        // 第二次：缓存命中 -> 不再查库，缓存里的用户信息可还原
        when(valueOps.get("auth:user:demo")).thenReturn(cachedJson);
        UserDetails second = service.loadUserByUsername("demo");

        assertThat(second).isInstanceOf(LoginUser.class);
        assertThat(((LoginUser) second).getUser().getEmail()).isEqualTo("demo@example.com");
        assertThat(second.getUsername()).isEqualTo("demo");
        assertThat(second.getAuthorities())
                .extracting("authority")
                .containsExactlyInAnyOrder("ROLE_USER", "user:info", "user:query");
        verify(userDao, times(1)).selectByUsername("demo");
        verify(userDao, times(1)).selectRoleCodesByUsername("demo");
        verify(userDao, times(1)).selectPermissionCodesByUsername("demo");
    }

    @Test
    void redisFailureFallsBackToDatabase() {
        User user = new User();
        user.setUsername("demo");
        user.setPassword("$2a$10$hash");
        user.setEnabled(true);
        when(valueOps.get("auth:user:demo")).thenThrow(new RedisConnectionFailureException("down"));
        when(userDao.selectByUsername("demo")).thenReturn(user);
        when(userDao.selectRoleCodesByUsername("demo")).thenReturn(List.of("ROLE_USER"));
        when(userDao.selectPermissionCodesByUsername("demo")).thenReturn(List.of("user:info"));

        UserDetails details = service.loadUserByUsername("demo");

        assertThat(details.getUsername()).isEqualTo("demo");
        // Redis 故障后进入退避期，本次不再尝试写缓存
        verify(valueOps, never()).set(anyString(), anyString(), any(Duration.class));
    }
}
