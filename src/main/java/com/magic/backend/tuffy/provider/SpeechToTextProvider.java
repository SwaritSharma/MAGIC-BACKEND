package com.magic.backend.tuffy.provider;

public interface SpeechToTextProvider {
    String transcribeAudio(byte[] audioData);
    String transcribeAudio(byte[] audioData, String language, String format);
}
