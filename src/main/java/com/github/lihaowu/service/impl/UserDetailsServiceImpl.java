package com.github.lihaowu.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.lihaowu.dao.UserDao;
import com.github.lihaowu.dto.CachedUser;
import com.github.lihaowu.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * 从数据库加载用户：BCrypt 密码校验由 DaoAuthenticationProvider 完成，权限来自 sys_role.code。
 * <p>JWT 过滤器每个请求都会调用本方法，因此这里加了一层 Redis 短 TTL 缓存
 * （key = auth:user:{username}）：命中时不再查库；Redis 不可用时降级为直接查库，
 * 并做 30 秒退避，避免每次请求都等待连接超时。</p>
 * <p>注意：缓存了 BCrypt 哈希（非明文）；角色/禁用状态变更最多延迟 TTL 生效，
 * 用户或角色更新后应调用 {@link #evict(String)} 主动失效。</p>
 */
@Slf4j
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private static final String CACHE_KEY_PREFIX = "auth:user:";
    private static final long REDIS_RETRY_SECONDS = 30;

    private final UserDao userDao;
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final long cacheTtlSeconds;

    private volatile Instant redisRetryAt = Instant.EPOCH;

    public UserDetailsServiceImpl(UserDao userDao,
                                  StringRedisTemplate redis,
                                  ObjectMapper objectMapper,
                                  @Value("${app.auth.user-cache-ttl-seconds:60}") long cacheTtlSeconds) {
        this.userDao = userDao;
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.cacheTtlSeconds = cacheTtlSeconds;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (username == null || username.isBlank()) {
            throw new UsernameNotFoundException("用户名不能为空");
        }
        CachedUser cached = getFromCache(username);
        if (cached == null) {
            User user = userDao.selectByUsername(username);
            if (user == null) {
                throw new UsernameNotFoundException("用户名或密码错误");
            }
            List<String> roleCodes = userDao.selectRoleCodesByUsername(username);
            cached = new CachedUser(user.getUsername(), user.getPassword(),
                    Boolean.TRUE.equals(user.getEnabled()), roleCodes);
            putToCache(username, cached);
        }
        return toUserDetails(cached);
    }

    /**
     * 用户/角色变更后调用，主动失效缓存（TTL 之外的第二道保障）。
     */
    public void evict(String username) {
        if (username == null || username.isBlank()) {
            return;
        }
        try {
            redis.delete(CACHE_KEY_PREFIX + username);
        } catch (Exception e) {
            markRedisDown(e);
        }
    }

    private UserDetails toUserDetails(CachedUser cached) {
        List<GrantedAuthority> authorities = cached.roleCodes().stream()
                .<GrantedAuthority>map(SimpleGrantedAuthority::new)
                .toList();
        return org.springframework.security.core.userdetails.User.builder()
                .username(cached.username())
                .password(cached.password())
                .authorities(authorities)
                .disabled(!cached.enabled())
                .build();
    }

    private CachedUser getFromCache(String username) {
        if (!redisAvailable()) {
            return null;
        }
        try {
            String json = redis.opsForValue().get(CACHE_KEY_PREFIX + username);
            if (json == null) {
                return null;
            }
            return objectMapper.readValue(json, CachedUser.class);
        } catch (Exception e) {
            markRedisDown(e);
            return null;
        }
    }

    private void putToCache(String username, CachedUser user) {
        if (!redisAvailable()) {
            return;
        }
        try {
            redis.opsForValue().set(CACHE_KEY_PREFIX + username,
                    objectMapper.writeValueAsString(user),
                    Duration.ofSeconds(cacheTtlSeconds));
        } catch (Exception e) {
            markRedisDown(e);
        }
    }

    private boolean redisAvailable() {
        return !Instant.now().isBefore(redisRetryAt);
    }

    private void markRedisDown(Exception e) {
        redisRetryAt = Instant.now().plusSeconds(REDIS_RETRY_SECONDS);
        log.warn("Redis 不可用，用户缓存降级为直接查库: {}", e.getMessage());
    }
}
