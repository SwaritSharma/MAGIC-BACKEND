package com.magic.backend.tuffy.provider;

public interface TextToSpeechProvider {
    byte[] generateAudio(String text, String voiceProfile);
    byte[] generateAudio(String text, String voiceProfile, double speed, double pitch);
}
