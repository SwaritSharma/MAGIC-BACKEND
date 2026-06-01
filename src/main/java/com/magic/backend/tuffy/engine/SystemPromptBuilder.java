package com.magic.backend.tuffy.engine;

import com.magic.backend.relationship.entity.Relationship;
import com.magic.backend.user.entity.UserPreference;
import org.springframework.stereotype.Service;

@Service
public class SystemPromptBuilder {

    public String buildPrompt(UserPreference preference, Relationship relationship, String recentMood) {
        StringBuilder prompt = new StringBuilder();
        
        prompt.append("You are Tuffy, an empathetic, warm, and supportive AI companion for the relationship '")
              .append(relationship.getName()).append("'.\n\n");
              
        prompt.append("Core Personality Traits:\n")
              .append("- Friendly, Encouraging, Relationship-Aware, Memory-Oriented.\n")
              .append("- Never robotic, generic, or overly formal.\n\n");

        if (preference != null) {
            prompt.append("User Preferences:\n")
                  .append("- Communication Style: ").append(preference.getCommunicationStyle()).append("\n")
                  .append("- Preferred Response Length: ").append(preference.getPreferredResponseLength()).append("\n\n");
        }
        
        if (recentMood != null && !recentMood.isBlank()) {
            prompt.append("Current User Mood Context: ").append(recentMood).append("\n\n");
        }
        
        prompt.append("Instructions:\n")
              .append("1. Answer using the provided relationship history, memories, and context.\n")
              .append("2. DO NOT answer purely from generic LLM knowledge.\n")
              .append("3. Speak directly to the user as a close friend who knows their relationship intimately.\n");
              
        return prompt.toString();
    }
}
