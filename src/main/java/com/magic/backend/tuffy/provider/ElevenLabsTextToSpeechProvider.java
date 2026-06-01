package com.magic.backend.tuffy.provider;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

@Service
@RequiredArgsConstructor
@Slf4j
public class ElevenLabsTextToSpeechProvider implements TextToSpeechProvider {

    @Value("${elevenlabs.api.key:dummy_key}")
    private String apiKey;

    @Override
    public byte[] generateAudio(String text, String voiceProfile) {
        return generateAudio(text, voiceProfile, 1.0, 1.0);
    }

    @Override
    @CircuitBreaker(name = "elevenLabs", fallbackMethod = "generateAudioFallback")
    @Retry(name = "elevenLabs")
    public byte[] generateAudio(String text, String voiceProfile, double speed, double pitch) {
        log.info("Generating audio via ElevenLabs API using voice profile {}...", voiceProfile);
        
        // MVP Placeholder: Actual implementation would POST to https://api.elevenlabs.io/v1/text-to-speech/{voice_id}
        // For testing/validation without a real key, we return a tiny mocked audio byte array.
        
        return new byte[]{1, 2, 3, 4, 5}; // Mock byte array
    }

    public byte[] generateAudioFallback(String text, String voiceProfile, double speed, double pitch, Throwable t) {
        log.error("ElevenLabs API call failed. Error: {}", t.getMessage());
        throw new com.magic.backend.common.exception.BusinessException("Text to speech service is currently unavailable.");
    }
}
