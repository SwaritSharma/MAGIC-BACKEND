package com.magic.backend.tuffy.provider;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class OpenRouterProviderTest {

    @Mock
    private WebClient webClient;

    @InjectMocks
    private OpenRouterProvider openRouterProvider;

    @Test
    @DisplayName("Provider returns a non-null response")
    void generateResponse_returnsResponse() {
        String response = openRouterProvider.generateResponse(
                "You are Tuffy...",
                "Context: user loves Shimla",
                "What was our first trip?"
        );

        assertThat(response).isNotNull();
        assertThat(response).isNotBlank();
    }

    @Test
    @DisplayName("Provider implements AiProvider interface")
    void provider_implementsInterface() {
        assertThat(openRouterProvider).isInstanceOf(AiProvider.class);
    }
}
