package com.magic.backend.tuffy.provider;

public interface AiProvider {
    String generateResponse(String systemPrompt, String context, String userMessage);
}
