package com.magic.backend.tuffy.voice.storage;

import com.magic.backend.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class LocalAudioStorageProvider implements AudioStorageProvider {

    @Value("${audio.storage.base-path:./audio-storage}")
    private String basePath;

    @Override
    public String storeAudio(byte[] audioData, String filename) {
        if (audioData == null || audioData.length == 0) {
            throw new BusinessException("Audio data cannot be empty");
        }

        try {
            Path storageDir = Paths.get(basePath);
            if (!Files.exists(storageDir)) {
                Files.createDirectories(storageDir);
            }

            // Generate a unique filename to prevent collisions, preserving original extension if present
            String extension = "";
            if (filename != null && filename.contains(".")) {
                extension = filename.substring(filename.lastIndexOf("."));
            }
            String uniqueFilename = UUID.randomUUID().toString() + extension;
            Path filePath = storageDir.resolve(uniqueFilename);

            Files.write(filePath, audioData);
            log.info("Stored audio file at {}", filePath.toAbsolutePath());
            
            // In a real local storage setup, this would be a URL path accessible via a static resource handler or a dedicated endpoint.
            // For now, we return the path string.
            return filePath.toString();
        } catch (IOException e) {
            log.error("Failed to store audio file", e);
            throw new BusinessException("Failed to store audio file: " + e.getMessage());
        }
    }

    @Override
    public byte[] retrieveAudio(String audioUrl) {
        try {
            Path filePath = Paths.get(audioUrl);
            if (!Files.exists(filePath)) {
                throw new BusinessException("Audio file not found at " + audioUrl);
            }
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            log.error("Failed to read audio file", e);
            throw new BusinessException("Failed to retrieve audio file: " + e.getMessage());
        }
    }

    @Override
    public void deleteAudio(String audioUrl) {
        if (audioUrl == null) return;
        try {
            Path filePath = Paths.get(audioUrl);
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.info("Deleted audio file at {}", filePath.toAbsolutePath());
            }
        } catch (IOException e) {
            log.error("Failed to delete audio file at {}", audioUrl, e);
            // Non-fatal error
        }
    }
}
