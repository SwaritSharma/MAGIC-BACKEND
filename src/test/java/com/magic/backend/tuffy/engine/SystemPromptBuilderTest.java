package com.magic.backend.tuffy.engine;

import com.magic.backend.relationship.entity.Relationship;
import com.magic.backend.relationship.entity.RelationshipStatus;
import com.magic.backend.user.entity.UserPreference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SystemPromptBuilderTest {

    private final SystemPromptBuilder builder = new SystemPromptBuilder();

    @Test
    @DisplayName("System prompt includes relationship name")
    void buildPrompt_includesRelationshipName() {
        Relationship rel = new Relationship();
        rel.setName("Our Universe");
        rel.setStatus(RelationshipStatus.ACTIVE);

        String prompt = builder.buildPrompt(null, rel, null);

        assertThat(prompt).contains("Our Universe");
        assertThat(prompt).contains("Tuffy");
    }

    @Test
    @DisplayName("System prompt includes user preferences when present")
    void buildPrompt_includesPreferences() {
        Relationship rel = new Relationship();
        rel.setName("TestRel");
        rel.setStatus(RelationshipStatus.ACTIVE);

        UserPreference pref = new UserPreference();
        pref.setCommunicationStyle("CASUAL");
        pref.setPreferredResponseLength("SHORT");

        String prompt = builder.buildPrompt(pref, rel, "Happy");

        assertThat(prompt).contains("CASUAL");
        assertThat(prompt).contains("SHORT");
        assertThat(prompt).contains("Happy");
    }

    @Test
    @DisplayName("System prompt enforces non-generic personality traits")
    void buildPrompt_enforcesPersonality() {
        Relationship rel = new Relationship();
        rel.setName("TestRel");
        rel.setStatus(RelationshipStatus.ACTIVE);

        String prompt = builder.buildPrompt(null, rel, null);

        assertThat(prompt).contains("Never robotic, generic, or overly formal");
        assertThat(prompt).contains("DO NOT answer purely from generic LLM knowledge");
    }

    @Test
    @DisplayName("System prompt adapts for mood context")
    void buildPrompt_adaptsMood() {
        Relationship rel = new Relationship();
        rel.setName("TestRel");
        rel.setStatus(RelationshipStatus.ACTIVE);

        String prompt = builder.buildPrompt(null, rel, "User seems stressed today");

        assertThat(prompt).contains("User seems stressed today");
    }
}
