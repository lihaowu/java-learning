package com.github.lihaowu.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * JWT 黑名单：登出后按 jti 失效 Token。
 * <p>优先写 Redis（支持多实例、按剩余有效期自动过期）；Redis 不可用时降级为进程内缓存，
 * 保证开发环境（Redis 在未启动的 VM 上）仍可完成登出演示。</p>
 */
@Slf4j
@Service
public class TokenBlacklistService {

    private static final String KEY_PREFIX = "jwt:blacklist:";
    private static final long REDIS_RETRY_SECONDS = 30;

    private final StringRedisTemplate redis;
    private final ConcurrentMap<String, Instant> localCache = new ConcurrentHashMap<>();
    private volatile Instant redisRetryAt = Instant.EPOCH;

    public TokenBlacklistService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public void blacklist(String jti, Duration ttl) {
        if (jti == null || ttl == null || ttl.isNegative() || ttl.isZero()) {
            return;
        }
        localCache.put(jti, Instant.now().plus(ttl));
        if (!redisAvailable()) {
            return;
        }
        try {
            redis.opsForValue().set(KEY_PREFIX + jti, "1", ttl);
        } catch (Exception e) {
            markRedisDown(e);
        }
    }

    public boolean isBlacklisted(String jti) {
        if (jti == null) {
            return false;
        }
        if (localHit(jti)) {
            return true;
        }
        if (!redisAvailable()) {
            return false;
        }
        try {
            if (Boolean.TRUE.equals(redis.hasKey(KEY_PREFIX + jti))) {
                localCache.put(jti, Instant.now().plus(Duration.ofHours(24)));
                return true;
            }
            return false;
        } catch (Exception e) {
            markRedisDown(e);
            return false;
        }
    }

    private boolean localHit(String jti) {
        Instant expireAt = localCache.get(jti);
        if (expireAt == null) {
            return false;
        }
        if (expireAt.isAfter(Instant.now())) {
            return true;
        }
        localCache.remove(jti);
        return false;
    }

    private boolean redisAvailable() {
        return !Instant.now().isBefore(redisRetryAt);
    }

    private void markRedisDown(Exception e) {
        redisRetryAt = Instant.now().plusSeconds(REDIS_RETRY_SECONDS);
        log.warn("Redis 不可用，JWT 黑名单降级为进程内缓存: {}", e.getMessage());
    }
}
