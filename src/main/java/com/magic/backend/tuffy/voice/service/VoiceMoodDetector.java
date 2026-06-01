package com.magic.backend.tuffy.voice.service;

import com.magic.backend.tuffy.voice.entity.VoiceMood;
import org.springframework.stereotype.Service;

@Service
public class VoiceMoodDetector {

    public VoiceMood detectMoodFromTranscript(String transcript) {
        if (transcript == null || transcript.isBlank()) {
            return VoiceMood.NEUTRAL;
        }
        
        String lowerTranscript = transcript.toLowerCase();
        
        if (lowerTranscript.matches(".*\\b(happy|joy|excited|great|awesome|wonderful|love)\\b.*")) {
            return VoiceMood.HAPPY;
        } else if (lowerTranscript.matches(".*\\b(sad|depressed|unhappy|cry|terrible|bad)\\b.*")) {
            return VoiceMood.SAD;
        } else if (lowerTranscript.matches(".*\\b(stressed|overwhelmed|pressure|busy|exhausted)\\b.*")) {
            return VoiceMood.STRESSED;
        } else if (lowerTranscript.matches(".*\\b(anxious|nervous|worried|fear|scared)\\b.*")) {
            return VoiceMood.ANXIOUS;
        } else if (lowerTranscript.matches(".*\\b(excited|thrilled|pumped|amazing|wow)\\b.*")) {
            return VoiceMood.EXCITED;
        }
        
        return VoiceMood.NEUTRAL;
    }
}
