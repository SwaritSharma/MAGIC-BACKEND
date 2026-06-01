package com.magic.backend.tuffy.voice.service;

import com.magic.backend.tuffy.voice.entity.VoiceMood;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class VoiceMoodDetectorTest {

    private VoiceMoodDetector detector;

    @BeforeEach
    void setUp() {
        detector = new VoiceMoodDetector();
    }

    @Test
    @DisplayName("Should return NEUTRAL for null or empty transcript")
    void testEmptyTranscript() {
        assertThat(detector.detectMoodFromTranscript(null)).isEqualTo(VoiceMood.NEUTRAL);
        assertThat(detector.detectMoodFromTranscript("   ")).isEqualTo(VoiceMood.NEUTRAL);
    }

    @Test
    @DisplayName("Should detect HAPPY mood")
    void testDetectHappy() {
        assertThat(detector.detectMoodFromTranscript("I am so happy today!")).isEqualTo(VoiceMood.HAPPY);
        assertThat(detector.detectMoodFromTranscript("This is a wonderful surprise.")).isEqualTo(VoiceMood.HAPPY);
    }

    @Test
    @DisplayName("Should detect SAD mood")
    void testDetectSad() {
        assertThat(detector.detectMoodFromTranscript("I feel really sad about this.")).isEqualTo(VoiceMood.SAD);
        assertThat(detector.detectMoodFromTranscript("It was a terrible day.")).isEqualTo(VoiceMood.SAD);
    }

    @Test
    @DisplayName("Should detect STRESSED mood")
    void testDetectStressed() {
        assertThat(detector.detectMoodFromTranscript("I am extremely stressed out.")).isEqualTo(VoiceMood.STRESSED);
        assertThat(detector.detectMoodFromTranscript("Too much pressure at work.")).isEqualTo(VoiceMood.STRESSED);
    }
    
    @Test
    @DisplayName("Should detect ANXIOUS mood")
    void testDetectAnxious() {
        assertThat(detector.detectMoodFromTranscript("I'm feeling anxious about the test.")).isEqualTo(VoiceMood.ANXIOUS);
    }

    @Test
    @DisplayName("Should default to NEUTRAL when no keywords match")
    void testDetectNeutral() {
        assertThat(detector.detectMoodFromTranscript("I bought some groceries.")).isEqualTo(VoiceMood.NEUTRAL);
    }
}
