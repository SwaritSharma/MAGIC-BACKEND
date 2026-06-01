package com.magic.backend.tuffy.engine;

import com.magic.backend.tuffy.entity.TuffyFact;
import com.magic.backend.tuffy.entity.TuffyFactType;
import com.magic.backend.tuffy.repository.TuffyFactRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FactSearchServiceTest {

    @Mock
    private TuffyFactRepository factRepository;

    @InjectMocks
    private FactSearchService factSearchService;

    @Test
    @DisplayName("searchRelevantFacts returns facts matching keyword")
    void searchRelevantFacts_keywordMatch() {
        UUID relId = UUID.randomUUID();
        TuffyFact fact1 = TuffyFact.builder().fact("Favorite song is Yellow").factType(TuffyFactType.MUSIC).build();
        TuffyFact fact2 = TuffyFact.builder().fact("First trip was Shimla").factType(TuffyFactType.MEMORY).build();

        when(factRepository.findByRelationshipId(relId)).thenReturn(List.of(fact1, fact2));

        List<TuffyFact> results = factSearchService.searchRelevantFacts(relId, "Yellow");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getFact()).contains("Yellow");
    }

    @Test
    @DisplayName("searchRelevantFacts returns all facts for blank query")
    void searchRelevantFacts_blankQuery() {
        UUID relId = UUID.randomUUID();
        TuffyFact fact1 = TuffyFact.builder().fact("Fact 1").build();
        TuffyFact fact2 = TuffyFact.builder().fact("Fact 2").build();

        when(factRepository.findByRelationshipId(relId)).thenReturn(List.of(fact1, fact2));

        List<TuffyFact> results = factSearchService.searchRelevantFacts(relId, "");

        assertThat(results).hasSize(2);
    }

    @Test
    @DisplayName("searchRelevantFacts is case-insensitive")
    void searchRelevantFacts_caseInsensitive() {
        UUID relId = UUID.randomUUID();
        TuffyFact fact = TuffyFact.builder().fact("Birthday is 14 March").build();

        when(factRepository.findByRelationshipId(relId)).thenReturn(List.of(fact));

        List<TuffyFact> results = factSearchService.searchRelevantFacts(relId, "birthday");

        assertThat(results).hasSize(1);
    }

    @Test
    @DisplayName("searchRelevantFacts returns empty for no match")
    void searchRelevantFacts_noMatch() {
        UUID relId = UUID.randomUUID();
        TuffyFact fact = TuffyFact.builder().fact("First trip was Shimla").build();

        when(factRepository.findByRelationshipId(relId)).thenReturn(List.of(fact));

        List<TuffyFact> results = factSearchService.searchRelevantFacts(relId, "nonexistent");

        assertThat(results).isEmpty();
    }
}
