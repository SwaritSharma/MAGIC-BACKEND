package com.magic.backend.tuffy.engine;

import com.magic.backend.memory.entity.Memory;
import com.magic.backend.memory.repository.MemoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MemorySearchService {

    private final MemoryRepository memoryRepository;

    public List<Memory> searchRelevantMemories(UUID relationshipId, String query, int limit) {
        log.info("Searching memories for relationship {} with query: {}", relationshipId, query);
        Page<Memory> results = memoryRepository.searchMemories(
                relationshipId,
                query,
                null,
                null,
                null,
                null,
                PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "memoryDate")));
        return results.getContent();
    }

    public List<Memory> getRecentMemories(UUID relationshipId, int limit) {
        return memoryRepository.findByRelationshipId(relationshipId, PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "memoryDate"))).getContent();
    }
}
