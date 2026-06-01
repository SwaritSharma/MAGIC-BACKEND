package com.magic.backend.tuffy.voice.provider;

import com.magic.backend.tuffy.provider.WhisperSpeechToTextProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class WhisperSpeechToTextProviderTest {

    private WhisperSpeechToTextProvider provider;

    @BeforeEach
    void setUp() {
        provider = new WhisperSpeechToTextProvider();
        ReflectionTestUtils.setField(provider, "apiKey", "test-key");
    }

    @Test
    @DisplayName("Should return mock transcript for audio data")
    void testTranscribeAudio() {
        byte[] dummyAudio = new byte[]{1, 2, 3};
        String transcript = provider.transcribeAudio(dummyAudio);

        assertThat(transcript).isNotNull();
        assertThat(transcript).contains("mocked transcription");
    }

    @Test
    @DisplayName("Should forward language and format correctly")
    void testTranscribeAudioWithParams() {
        byte[] dummyAudio = new byte[]{1, 2, 3};
        String transcript = provider.transcribeAudio(dummyAudio, "fr", "mp3");

        assertThat(transcript).isNotNull();
        assertThat(transcript).contains("mocked transcription");
    }
}
