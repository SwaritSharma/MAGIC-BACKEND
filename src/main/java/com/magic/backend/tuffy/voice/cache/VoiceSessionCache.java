package com.magic.backend.tuffy.voice.cache;

import com.magic.backend.common.service.RedisService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VoiceSessionCache {

    private final RedisService redisService;
    private static final String PREFIX = "voice:session:";
    private static final long TTL_SECONDS = 600; // 10 minutes

    public void cacheSessionId(UUID userId, UUID relationshipId, UUID sessionId) {
        redisService.set(PREFIX + userId + ":" + relationshipId, sessionId.toString(), TTL_SECONDS);
    }

    public UUID getSessionId(UUID userId, UUID relationshipId) {
        Object val = redisService.get(PREFIX + userId + ":" + relationshipId);
        return val != null ? UUID.fromString(val.toString()) : null;
    }

    public void invalidateSession(UUID userId, UUID relationshipId) {
        redisService.delete(PREFIX + userId + ":" + relationshipId);
    }
}
