package com.magic.backend.tuffy.voice.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class VoiceRateLimiter {

    private final RedisTemplate<String, Object> redisTemplate;
    private static final String PREFIX = "voice:rate:";
    private static final int MAX_CALLS_PER_MINUTE = 30;

    public boolean allowRequest(UUID userId) {
        String key = PREFIX + userId;
        try {
            Long count = redisTemplate.opsForValue().increment(key);
            if (count != null && count == 1) {
                redisTemplate.expire(key, Duration.ofMinutes(1));
            }
            return count != null && count <= MAX_CALLS_PER_MINUTE;
        } catch (Exception e) {
            log.warn("Redis rate limiting failed, allowing request to proceed", e);
            return true; // Fail open
        }
    }
}
