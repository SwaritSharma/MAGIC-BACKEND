package com.magic.backend.music.client;

import com.magic.backend.common.service.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

/**
 * Manages Spotify Client Credentials OAuth2 token.
 *
 * Tokens are cached in Redis with a TTL slightly shorter than the
 * Spotify-issued expiry (typically 3600s). On cache miss, a new token
 * is fetched and stored automatically.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SpotifyTokenService {

    private static final String REDIS_TOKEN_KEY = "spotify:access_token";
    private static final long TOKEN_TTL_BUFFER_SECONDS = 60;

    private final RedisService redisService;

    @Value("${spotify.client-id}")
    private String clientId;

    @Value("${spotify.client-secret}")
    private String clientSecret;

    @Value("${spotify.token-url}")
    private String tokenUrl;

    /**
     * Returns a valid Spotify access token.
     * First checks Redis cache; if absent/expired, fetches a fresh one.
     */
    public String getAccessToken() {
        Object cached = redisService.get(REDIS_TOKEN_KEY);
        if (cached instanceof String token) {
            log.debug("Spotify token served from Redis cache");
            return token;
        }
        return fetchAndCacheToken();
    }

    private String fetchAndCacheToken() {
        log.info("Fetching new Spotify access token via Client Credentials flow");

        WebClient tokenClient = WebClient.builder()
                .baseUrl(tokenUrl)
                .build();

        MultiValueMap<String, String> formBody = new LinkedMultiValueMap<>();
        formBody.add("grant_type", "client_credentials");

        @SuppressWarnings("unchecked")
        Map<String, Object> response = tokenClient.post()
                .headers(h -> h.setBasicAuth(clientId, clientSecret))
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData(formBody))
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        if (response == null || !response.containsKey("access_token")) {
            throw new IllegalStateException(
                    "Failed to obtain Spotify access token — check client credentials in application.properties");
        }

        String accessToken = (String) response.get("access_token");
        int expiresIn = (int) response.get("expires_in");
        long ttlSeconds = Math.max(expiresIn - TOKEN_TTL_BUFFER_SECONDS, 60);

        redisService.set(REDIS_TOKEN_KEY, accessToken, ttlSeconds);
        log.info("Spotify access token cached in Redis for {}s", ttlSeconds);

        return accessToken;
    }
}
