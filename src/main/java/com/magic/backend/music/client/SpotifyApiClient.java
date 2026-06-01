package com.magic.backend.music.client;

import com.magic.backend.music.dto.SpotifyAlbumDto;
import com.magic.backend.music.dto.SpotifyArtistDto;
import com.magic.backend.music.dto.SpotifySearchResponse;
import com.magic.backend.music.dto.SpotifyTrackDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.time.Duration;
import org.springframework.http.HttpStatus;
import reactor.util.retry.Retry;
import com.magic.backend.common.exception.BusinessException;

/**
 * WebClient wrapper for the Spotify Web API.
 * 
 * All calls use the access token managed by {@link SpotifyTokenService}.
 * Responses are mapped from Spotify JSON into our normalized DTOs.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class SpotifyApiClient {

    private final SpotifyTokenService spotifyTokenService;

    @Value("${spotify.api-base-url}")
    private String apiBaseUrl;

    // ────────────────────────────────────────────────────────────────────
    // Search
    // ────────────────────────────────────────────────────────────────────

    /**
     * Search Spotify for tracks, artists, or albums.
     * @param query  search query string
     * @param type   comma-separated types: "track", "artist", "album"
     * @param limit  max results per type (1-50)
     */
    @SuppressWarnings("unchecked")
    public SpotifySearchResponse search(String query, String type, int limit) {
        log.info("Spotify search: query='{}', type='{}', limit={}", query, type, limit);

        Map<String, Object> body = webClient().get()
                .uri(uriBuilder -> uriBuilder
                        .path("/search")
                        .queryParam("q", query)
                        .queryParam("type", type)
                        .queryParam("limit", Math.min(limit, 50))
                        .build())
                .retrieve()
                .onStatus(status -> status.value() == 429, response -> 
                    response.createException().flatMap(e -> reactor.core.publisher.Mono.error(new BusinessException("Spotify rate limit exceeded"))))
                .bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(5))
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(1))
                        .filter(throwable -> throwable instanceof java.util.concurrent.TimeoutException || 
                               (throwable instanceof org.springframework.web.reactive.function.client.WebClientResponseException && 
                               ((org.springframework.web.reactive.function.client.WebClientResponseException) throwable).getStatusCode().is5xxServerError())))
                .block();

        SpotifySearchResponse response = SpotifySearchResponse.builder()
                .tracks(new ArrayList<>())
                .artists(new ArrayList<>())
                .albums(new ArrayList<>())
                .build();

        if (body == null) return response;

        // Parse tracks
        if (body.containsKey("tracks")) {
            Map<String, Object> tracksObj = (Map<String, Object>) body.get("tracks");
            List<Map<String, Object>> items = (List<Map<String, Object>>) tracksObj.get("items");
            if (items != null) {
                response.setTracks(items.stream().map(this::mapTrack).toList());
            }
        }

        // Parse artists
        if (body.containsKey("artists")) {
            Map<String, Object> artistsObj = (Map<String, Object>) body.get("artists");
            List<Map<String, Object>> items = (List<Map<String, Object>>) artistsObj.get("items");
            if (items != null) {
                response.setArtists(items.stream().map(this::mapArtist).toList());
            }
        }

        // Parse albums
        if (body.containsKey("albums")) {
            Map<String, Object> albumsObj = (Map<String, Object>) body.get("albums");
            List<Map<String, Object>> items = (List<Map<String, Object>>) albumsObj.get("items");
            if (items != null) {
                response.setAlbums(items.stream().map(this::mapAlbumSummary).toList());
            }
        }

        return response;
    }

    // ────────────────────────────────────────────────────────────────────
    // Single Resource Fetch
    // ────────────────────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    public SpotifyTrackDto getTrack(String spotifyId) {
        log.info("Spotify getTrack: {}", spotifyId);
        Map<String, Object> body = webClient().get()
                .uri("/tracks/{id}", spotifyId)
                .retrieve()
                .onStatus(status -> status.value() == 429, response -> 
                    response.createException().flatMap(e -> reactor.core.publisher.Mono.error(new BusinessException("Spotify rate limit exceeded"))))
                .bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(5))
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(1))
                        .filter(throwable -> throwable instanceof java.util.concurrent.TimeoutException || 
                               (throwable instanceof org.springframework.web.reactive.function.client.WebClientResponseException && 
                               ((org.springframework.web.reactive.function.client.WebClientResponseException) throwable).getStatusCode().is5xxServerError())))
                .block();
        return body != null ? mapTrack(body) : null;
    }

    @SuppressWarnings("unchecked")
    public SpotifyArtistDto getArtist(String spotifyId) {
        log.info("Spotify getArtist: {}", spotifyId);
        Map<String, Object> body = webClient().get()
                .uri("/artists/{id}", spotifyId)
                .retrieve()
                .onStatus(status -> status.value() == 429, response -> 
                    response.createException().flatMap(e -> reactor.core.publisher.Mono.error(new BusinessException("Spotify rate limit exceeded"))))
                .bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(5))
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(1))
                        .filter(throwable -> throwable instanceof java.util.concurrent.TimeoutException || 
                               (throwable instanceof org.springframework.web.reactive.function.client.WebClientResponseException && 
                               ((org.springframework.web.reactive.function.client.WebClientResponseException) throwable).getStatusCode().is5xxServerError())))
                .block();
        return body != null ? mapArtist(body) : null;
    }

    @SuppressWarnings("unchecked")
    public SpotifyAlbumDto getAlbum(String spotifyId) {
        log.info("Spotify getAlbum: {}", spotifyId);
        Map<String, Object> body = webClient().get()
                .uri("/albums/{id}", spotifyId)
                .retrieve()
                .onStatus(status -> status.value() == 429, response -> 
                    response.createException().flatMap(e -> reactor.core.publisher.Mono.error(new BusinessException("Spotify rate limit exceeded"))))
                .bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(5))
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(1))
                        .filter(throwable -> throwable instanceof java.util.concurrent.TimeoutException || 
                               (throwable instanceof org.springframework.web.reactive.function.client.WebClientResponseException && 
                               ((org.springframework.web.reactive.function.client.WebClientResponseException) throwable).getStatusCode().is5xxServerError())))
                .block();
        return body != null ? mapAlbumFull(body) : null;
    }

    // ────────────────────────────────────────────────────────────────────
    // Internal helpers
    // ────────────────────────────────────────────────────────────────────

    private WebClient webClient() {
        String token = spotifyTokenService.getAccessToken();
        return WebClient.builder()
                .baseUrl(apiBaseUrl)
                .defaultHeader("Authorization", "Bearer " + token)
                .build();
    }

    @SuppressWarnings("unchecked")
    private SpotifyTrackDto mapTrack(Map<String, Object> item) {
        // Extract primary artist
        List<Map<String, Object>> artists = (List<Map<String, Object>>) item.get("artists");
        String artistName = artists != null && !artists.isEmpty() ? (String) artists.get(0).get("name") : "Unknown";
        String artistSpotifyId = artists != null && !artists.isEmpty() ? (String) artists.get(0).get("id") : null;

        // Extract album
        Map<String, Object> album = (Map<String, Object>) item.get("album");
        String albumName = album != null ? (String) album.get("name") : null;
        String albumSpotifyId = album != null ? (String) album.get("id") : null;
        String coverArtUrl = extractBestImage(album);

        // Extract release year
        Integer releaseYear = null;
        if (album != null && album.get("release_date") != null) {
            String releaseDate = (String) album.get("release_date");
            try {
                releaseYear = Integer.parseInt(releaseDate.substring(0, 4));
            } catch (Exception ignored) { }
        }

        return SpotifyTrackDto.builder()
                .spotifyId((String) item.get("id"))
                .title((String) item.get("name"))
                .artistName(artistName)
                .artistSpotifyId(artistSpotifyId)
                .albumName(albumName)
                .albumSpotifyId(albumSpotifyId)
                .coverArtUrl(coverArtUrl)
                .previewUrl((String) item.get("preview_url"))
                .durationMs(item.get("duration_ms") != null ? ((Number) item.get("duration_ms")).intValue() : null)
                .releaseYear(releaseYear)
                .build();
    }

    @SuppressWarnings("unchecked")
    private SpotifyArtistDto mapArtist(Map<String, Object> item) {
        List<String> genresList = (List<String>) item.get("genres");
        String[] genres = genresList != null ? genresList.toArray(new String[0]) : new String[0];

        String imageUrl = extractBestImageDirect(item);

        return SpotifyArtistDto.builder()
                .spotifyId((String) item.get("id"))
                .name((String) item.get("name"))
                .imageUrl(imageUrl)
                .popularity(item.get("popularity") != null ? ((Number) item.get("popularity")).intValue() : null)
                .genres(genres)
                .build();
    }

    @SuppressWarnings("unchecked")
    private SpotifyAlbumDto mapAlbumSummary(Map<String, Object> item) {
        List<Map<String, Object>> artists = (List<Map<String, Object>>) item.get("artists");
        String artistName = artists != null && !artists.isEmpty() ? (String) artists.get(0).get("name") : "Unknown";

        Integer releaseYear = null;
        if (item.get("release_date") != null) {
            try {
                releaseYear = Integer.parseInt(((String) item.get("release_date")).substring(0, 4));
            } catch (Exception ignored) { }
        }

        return SpotifyAlbumDto.builder()
                .spotifyId((String) item.get("id"))
                .name((String) item.get("name"))
                .artistName(artistName)
                .coverArtUrl(extractBestImageDirect(item))
                .releaseYear(releaseYear)
                .totalTracks(item.get("total_tracks") != null ? ((Number) item.get("total_tracks")).intValue() : null)
                .tracks(Collections.emptyList())
                .build();
    }

    @SuppressWarnings("unchecked")
    private SpotifyAlbumDto mapAlbumFull(Map<String, Object> item) {
        SpotifyAlbumDto album = mapAlbumSummary(item);

        // Full album endpoint includes tracks.items
        Map<String, Object> tracksObj = (Map<String, Object>) item.get("tracks");
        if (tracksObj != null) {
            List<Map<String, Object>> trackItems = (List<Map<String, Object>>) tracksObj.get("items");
            if (trackItems != null) {
                // Album track items don't have nested album — inject it for consistent mapping
                album.setTracks(trackItems.stream().map(t -> {
                    t.put("album", item); // inject parent album for coverArtUrl extraction
                    return mapTrack(t);
                }).toList());
            }
        }
        return album;
    }

    /**
     * Extract best (largest) image URL from a Spotify object with an "images" array.
     * Used for album objects nested inside track responses.
     */
    @SuppressWarnings("unchecked")
    private String extractBestImage(Map<String, Object> container) {
        if (container == null) return null;
        return extractBestImageDirect(container);
    }

    @SuppressWarnings("unchecked")
    private String extractBestImageDirect(Map<String, Object> item) {
        List<Map<String, Object>> images = (List<Map<String, Object>>) item.get("images");
        if (images == null || images.isEmpty()) return null;
        // First image is typically the largest
        return (String) images.get(0).get("url");
    }
}
