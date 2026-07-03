package com.chms.child_health_system.common;

import com.chms.child_health_system.entity.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.UUID;

@Component
public class TokenStore {

    private static final String TOKEN_KEY_PREFIX = "chms:login:token:";
    private static final Duration TOKEN_TTL = Duration.ofHours(24);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public TokenStore(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public String createToken(User user) {
        String token = UUID.randomUUID().toString();
        LoginUser loginUser = new LoginUser(
                user.getId(),
                user.getUsername(),
                user.getRealName(),
                user.getRole(),
                user.getStatus()
        );
        try {
            // 登录成功后把必要用户信息写入 Redis，后续拦截器通过 token 直接校验登录态。
            redisTemplate.opsForValue().set(buildKey(token), objectMapper.writeValueAsString(loginUser), TOKEN_TTL);
        } catch (Exception e) {
            throw new RuntimeException("登录状态写入 Redis 失败，请检查 Redis 服务是否启动", e);
        }
        return token;
    }

    public LoginUser getUser(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        try {
            String json = redisTemplate.opsForValue().get(buildKey(token));
            if (json == null || json.isBlank()) {
                return null;
            }
            return objectMapper.readValue(json, LoginUser.class);
        } catch (Exception e) {
            return null;
        }
    }

    public void removeToken(String token) {
        if (token == null || token.isBlank()) {
            return;
        }
        redisTemplate.delete(buildKey(token));
    }

    private String buildKey(String token) {
        return TOKEN_KEY_PREFIX + token;
    }

    public record LoginUser(
            Integer id,
            String username,
            String realName,
            String role,
            Integer status
    ) {
    }
}
