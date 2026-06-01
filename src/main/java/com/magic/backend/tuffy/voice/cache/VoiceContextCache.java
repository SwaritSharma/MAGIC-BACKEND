package com.magic.backend.tuffy.voice.cache;

import com.magic.backend.common.service.RedisService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VoiceContextCache {

    private final RedisService redisService;
    private static final String PREFIX = "voice:context:";
    private static final long TTL_SECONDS = 300; // 5 minutes

    public void cacheContext(UUID sessionId, String context) {
        redisService.set(PREFIX + sessionId, context, TTL_SECONDS);
    }

    public String getContext(UUID sessionId) {
        Object val = redisService.get(PREFIX + sessionId);
        return val != null ? val.toString() : null;
    }

    public void invalidateContext(UUID sessionId) {
        redisService.delete(PREFIX + sessionId);
    }
}
