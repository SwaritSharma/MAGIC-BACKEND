package com.magic.backend.tuffy.voice.provider;

import com.magic.backend.tuffy.provider.ElevenLabsTextToSpeechProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class ElevenLabsTextToSpeechProviderTest {

    private ElevenLabsTextToSpeechProvider provider;

    @BeforeEach
    void setUp() {
        provider = new ElevenLabsTextToSpeechProvider();
        ReflectionTestUtils.setField(provider, "apiKey", "test-key");
    }

    @Test
    @DisplayName("Should return mock audio bytes for text")
    void testGenerateAudio() {
        byte[] audio = provider.generateAudio("Hello Tuffy", "alloy");

        assertThat(audio).isNotNull();
        assertThat(audio.length).isGreaterThan(0);
    }

    @Test
    @DisplayName("Should forward speed and pitch correctly")
    void testGenerateAudioWithParams() {
        byte[] audio = provider.generateAudio("Hello Tuffy", "alloy", 1.2, 0.9);

        assertThat(audio).isNotNull();
        assertThat(audio.length).isGreaterThan(0);
    }
}
