package com.github.lihaowu.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.lihaowu.dao.UserDao;
import com.github.lihaowu.dto.CachedUser;
import com.github.lihaowu.model.User;
import com.github.lihaowu.security.LoginUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * 从数据库加载用户：BCrypt 密码校验由 DaoAuthenticationProvider 完成。
 * <p>权限（authorities）由两部分组成：角色码（sys_role.code，形如 ROLE_ADMIN）与
 * 权限码（sys_permission.code，形如 user:list），前者供 hasRole 使用，后者供 hasAuthority 使用。</p>
 * <p>JWT 过滤器每个请求都会调用本方法，因此这里加了一层 Redis 短 TTL 缓存
 * （key = auth:user:{username}）：命中时不再查库；Redis 不可用时降级为直接查库，
 * 并做 30 秒退避，避免每次请求都等待连接超时。</p>
 * <p>注意：缓存了 BCrypt 哈希（非明文）；角色/权限/禁用状态变更最多延迟 TTL 生效，
 * 用户、角色或权限更新后应调用 {@link #evict(String)} 主动失效。</p>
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
            List<String> permissionCodes = userDao.selectPermissionCodesByUsername(username);
            cached = CachedUser.from(user, roleCodes, permissionCodes);
            putToCache(username, cached);
        }
        return new LoginUser(cached.toUser(), combineAuthorities(cached));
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

    /**
     * 角色码 + 权限码合并为 authorities 列表；缓存反序列化的旧数据可能为 null，这里做兜底。
     */
    private List<String> combineAuthorities(CachedUser cached) {
        List<String> roles = cached.roleCodes() == null ? List.of() : cached.roleCodes();
        List<String> permissions = cached.permissionCodes() == null ? List.of() : cached.permissionCodes();
        List<String> authorities = new ArrayList<>(roles.size() + permissions.size());
        authorities.addAll(roles);
        authorities.addAll(permissions);
        return authorities;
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
