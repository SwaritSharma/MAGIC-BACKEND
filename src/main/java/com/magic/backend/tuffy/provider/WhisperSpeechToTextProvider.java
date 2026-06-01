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
public class WhisperSpeechToTextProvider implements SpeechToTextProvider {

    @Value("${whisper.api.key:dummy_key}")
    private String apiKey;

    @Override
    public String transcribeAudio(byte[] audioData) {
        return transcribeAudio(audioData, "en", "webm");
    }

    @Override
    @CircuitBreaker(name = "whisper", fallbackMethod = "transcribeAudioFallback")
    @Retry(name = "whisper")
    public String transcribeAudio(byte[] audioData, String language, String format) {
        log.info("Transcribing audio via Whisper API...");
        
        // MVP Placeholder: Actual implementation would POST to https://api.openai.com/v1/audio/transcriptions
        // For testing/validation without a real key, we return a mock transcript.
        
        return "This is a mocked transcription of the uploaded audio.";
    }

    public String transcribeAudioFallback(byte[] audioData, String language, String format, Throwable t) {
        log.error("Whisper API call failed. Error: {}", t.getMessage());
        throw new com.magic.backend.common.exception.BusinessException("Speech to text service is currently unavailable.");
    }
}
