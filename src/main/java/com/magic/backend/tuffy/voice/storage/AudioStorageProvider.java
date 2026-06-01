package com.magic.backend.tuffy.voice.storage;

public interface AudioStorageProvider {
    String storeAudio(byte[] audioData, String filename);
    byte[] retrieveAudio(String audioUrl);
    void deleteAudio(String audioUrl);
}
