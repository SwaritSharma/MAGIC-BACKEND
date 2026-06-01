package com.magic.backend.tuffy.provider;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
@Slf4j
public class OpenRouterProvider implements AiProvider {

    private final WebClient webClient;

    @Value("${openrouter.api.key:dummy_key}")
    private String apiKey;

    @Override
    @CircuitBreaker(name = "openRouter", fallbackMethod = "generateResponseFallback")
    @Retry(name = "openRouter")
    public String generateResponse(String systemPrompt, String context, String userMessage) {
        log.info("Generating response via OpenRouter...");
        
        // MVP Placeholder: Actual implementation would POST to OpenRouter's /v1/chat/completions
        // with the system prompt, context, and user message.
        // For testing/validation without a real key, we return a mock response.
        
        return "This is a mocked response from Tuffy Core. The AI is processing your request.";
    }

    public String generateResponseFallback(String systemPrompt, String context, String userMessage, Throwable t) {
        log.error("OpenRouter API call failed. Returning fallback response. Error: {}", t.getMessage());
        return "I'm having a little trouble thinking right now. Let's talk again in a moment!";
    }
}
