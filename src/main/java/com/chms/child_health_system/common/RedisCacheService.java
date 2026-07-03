package com.chms.child_health_system.common;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Set;

@Component
public class RedisCacheService {

    public static final String HOME_ADMIN_STATS = "chms:home:admin:stats";
    public static final String HOME_ADMIN_RECENT_APPOINTMENTS = "chms:home:admin:recent-appointments";
    public static final String HOME_ADMIN_LATEST_NOTICES = "chms:home:admin:latest-notices";
    private static final String HOME_CACHE_PATTERN = "chms:home:*";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public RedisCacheService(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public <T> T getJson(String key, TypeReference<T> typeReference) {
        try {
            String json = redisTemplate.opsForValue().get(key);
            if (json == null || json.isBlank()) {
                return null;
            }
            return objectMapper.readValue(json, typeReference);
        } catch (Exception e) {
            // 缓存内容异常时直接删除该 key，后续自动回源数据库重建缓存。
            redisTemplate.delete(key);
            return null;
        }
    }

    public void setJson(String key, Object value, Duration ttl) {
        try {
            redisTemplate.opsForValue().set(key, objectMapper.writeValueAsString(value), ttl);
        } catch (Exception ignored) {
            // 缓存写入失败不影响主业务查询结果，保持系统可用优先。
        }
    }

    public void delete(String key) {
        redisTemplate.delete(key);
    }

    public void evictHomeCache() {
        // 当前项目首页缓存 key 数量很少，使用 pattern 删除简单直观，适合本项目演示规模。
        Set<String> keys = redisTemplate.keys(HOME_CACHE_PATTERN);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
}
