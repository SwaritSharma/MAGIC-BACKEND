package com.magic.backend.tuffy.voice.storage;

import com.magic.backend.common.exception.BusinessException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LocalAudioStorageProviderTest {

    private LocalAudioStorageProvider provider;
    private String testBasePath;

    @BeforeEach
    void setUp() throws IOException {
        provider = new LocalAudioStorageProvider();
        testBasePath = "target/test-audio-" + UUID.randomUUID().toString();
        ReflectionTestUtils.setField(provider, "basePath", testBasePath);
    }

    @AfterEach
    void tearDown() throws IOException {
        Path path = Paths.get(testBasePath);
        if (Files.exists(path)) {
            Files.walk(path)
                .sorted(java.util.Comparator.reverseOrder())
                .map(Path::toFile)
                .forEach(java.io.File::delete);
        }
    }

    @Test
    @DisplayName("Should store and retrieve audio file successfully")
    void testStoreAndRetrieveAudio() {
        byte[] testData = "test audio content".getBytes();
        String filename = "test.webm";

        String url = provider.storeAudio(testData, filename);

        assertThat(url).isNotNull();
        assertThat(url).endsWith(".webm");
        assertThat(url).contains(testBasePath);

        byte[] retrieved = provider.retrieveAudio(url);
        assertThat(retrieved).isEqualTo(testData);
    }

    @Test
    @DisplayName("Should throw exception when storing empty data")
    void testStoreEmptyAudio() {
        assertThatThrownBy(() -> provider.storeAudio(new byte[0], "test.webm"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("cannot be empty");
    }

    @Test
    @DisplayName("Should delete audio file successfully")
    void testDeleteAudio() {
        byte[] testData = "test".getBytes();
        String url = provider.storeAudio(testData, "test.mp3");

        assertThat(Files.exists(Paths.get(url))).isTrue();

        provider.deleteAudio(url);

        assertThat(Files.exists(Paths.get(url))).isFalse();
    }
}
