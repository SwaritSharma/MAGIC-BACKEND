package com.magic.backend.tuffy.engine;

import com.magic.backend.tuffy.entity.TuffyRecommendation;
import com.magic.backend.tuffy.repository.TuffyRecommendationRepository;
import com.magic.backend.user.entity.User;
import com.magic.backend.relationship.entity.Relationship;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationEngine {

    private final TuffyRecommendationRepository recommendationRepository;

    public void generateDiarySuggestion(Relationship relationship, User user) {
        log.info("Generating diary suggestion for user {}", user.getId());
        
        TuffyRecommendation rec = TuffyRecommendation.builder()
                .relationship(relationship)
                .user(user)
                .recommendationType("DIARY")
                .content("You haven't written in your diary recently. Would you like to share your thoughts?")
                .actionUrl("/diary/new")
                .build();
                
        recommendationRepository.save(rec);
    }

    public void generateMemoryReminder(Relationship relationship, User user, String memoryTitle) {
        TuffyRecommendation rec = TuffyRecommendation.builder()
                .relationship(relationship)
                .user(user)
                .recommendationType("MEMORY")
                .content("Remember when you went to " + memoryTitle + "? It's a great memory to look back on!")
                .actionUrl("/vault/memories")
                .build();
                
        recommendationRepository.save(rec);
    }
}
