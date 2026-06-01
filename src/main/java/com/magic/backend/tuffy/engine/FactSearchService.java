package com.magic.backend.tuffy.engine;

import com.magic.backend.tuffy.entity.TuffyFact;
import com.magic.backend.tuffy.repository.TuffyFactRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FactSearchService {

    private final TuffyFactRepository factRepository;

    public List<TuffyFact> searchRelevantFacts(UUID relationshipId, String query) {
        log.info("Searching facts for relationship {} with query: {}", relationshipId, query);
        List<TuffyFact> allFacts = factRepository.findByRelationshipId(relationshipId);
        
        // MVP Keyword matching (A more robust solution would use specifications or full-text search)
        if (query == null || query.isBlank()) {
            return allFacts;
        }

        String lowerQuery = query.toLowerCase();
        return allFacts.stream()
                .filter(fact -> fact.getFact().toLowerCase().contains(lowerQuery))
                .collect(Collectors.toList());
    }

    @Cacheable(value = "tuffy_facts", key = "#relationshipId")
    public List<TuffyFact> getAllFacts(UUID relationshipId) {
        return factRepository.findByRelationshipId(relationshipId);
    }
}
