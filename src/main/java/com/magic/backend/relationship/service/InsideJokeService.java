package com.magic.backend.relationship.service;

import com.magic.backend.common.exception.ResourceNotFoundException;
import com.magic.backend.relationship.dto.InsideJokeRequest;
import com.magic.backend.relationship.dto.InsideJokeResponse;
import com.magic.backend.relationship.dto.RelationshipResponse;
import com.magic.backend.relationship.entity.InsideJoke;
import com.magic.backend.relationship.entity.Relationship;
import com.magic.backend.relationship.mapper.InsideJokeMapper;
import com.magic.backend.relationship.repository.InsideJokeRepository;
import com.magic.backend.relationship.repository.RelationshipRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InsideJokeService {

    private final InsideJokeRepository insideJokeRepository;
    private final RelationshipRepository relationshipRepository;
    private final RelationshipService relationshipService;
    private final InsideJokeMapper insideJokeMapper;

    @Transactional
    public InsideJokeResponse createJoke(UUID currentUserId, InsideJokeRequest request) {
        RelationshipResponse activeRel = relationshipService.getCurrentRelationship(currentUserId);
        Relationship relationship = relationshipRepository.findById(activeRel.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Active relationship not found"));

        InsideJoke joke = InsideJoke.builder()
                .relationship(relationship)
                .punchline(request.getPunchline())
                .context(request.getContext())
                .build();

        InsideJoke saved = insideJokeRepository.save(joke);
        log.info("Inside joke '{}' created for relationship ID {}", saved.getPunchline(), activeRel.getId());
        return insideJokeMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<InsideJokeResponse> getJokes(UUID currentUserId) {
        RelationshipResponse activeRel = relationshipService.getCurrentRelationship(currentUserId);
        
        List<InsideJoke> jokes = insideJokeRepository
                .findByRelationshipId(activeRel.getId());

        return jokes.stream()
                .map(insideJokeMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public InsideJokeResponse getJoke(UUID currentUserId, UUID jokeId) {
        InsideJoke joke = insideJokeRepository.findById(jokeId)
                .orElseThrow(() -> new ResourceNotFoundException("Inside joke not found: " + jokeId));

        relationshipService.validateMembership(currentUserId, joke.getRelationship().getId());
        return insideJokeMapper.toResponse(joke);
    }

    @Transactional
    public InsideJokeResponse updateJoke(UUID currentUserId, UUID jokeId, InsideJokeRequest request) {
        InsideJoke joke = insideJokeRepository.findById(jokeId)
                .orElseThrow(() -> new ResourceNotFoundException("Inside joke not found: " + jokeId));

        relationshipService.validateMembership(currentUserId, joke.getRelationship().getId());

        insideJokeMapper.updateEntityFromDto(request, joke);
        InsideJoke saved = insideJokeRepository.save(joke);
        log.info("Inside joke ID {} updated: '{}'", jokeId, saved.getPunchline());
        return insideJokeMapper.toResponse(saved);
    }

    @Transactional
    public void deleteJoke(UUID currentUserId, UUID jokeId) {
        InsideJoke joke = insideJokeRepository.findById(jokeId)
                .orElseThrow(() -> new ResourceNotFoundException("Inside joke not found: " + jokeId));

        relationshipService.validateMembership(currentUserId, joke.getRelationship().getId());

        insideJokeRepository.delete(joke);
        log.info("Inside joke ID {} deleted successfully", jokeId);
    }
}
