package com.golive.backend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.golive.backend.domain.payment.SubscriptionTier;
import com.golive.backend.domain.user.User;
import com.golive.backend.dto.payment.CreateSubscriptionTierRequest;
import com.golive.backend.dto.payment.SubscriptionTierResponse;
import com.golive.backend.exception.ResourceNotFoundException;
import com.golive.backend.exception.UnauthorizedException;
import com.golive.backend.repository.SubscriptionTierRepository;
import com.golive.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionTierService {

    private final SubscriptionTierRepository subscriptionTierRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public SubscriptionTierResponse createTier(Long creatorId, CreateSubscriptionTierRequest request) {
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        log.info("Creating subscription tier '{}' for creator: {}", request.getName(), creator.getUsername());

        SubscriptionTier tier = SubscriptionTier.builder()
                .creator(creator)
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .currency(request.getCurrency())
                .durationDays(request.getDurationDays())
                .benefitsJson(serializeBenefits(request.getBenefits()))
                .active(true)
                .build();

        tier = subscriptionTierRepository.save(tier);

        log.info("Subscription tier created: {} - ${} {}", tier.getName(), tier.getPrice(), tier.getCurrency());

        return mapToResponse(tier);
    }

    @Transactional(readOnly = true)
    public Page<SubscriptionTierResponse> getCreatorTiers(String creatorUsername, Pageable pageable) {
        User creator = userRepository.findByUsername(creatorUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Creator not found: " + creatorUsername));

        return subscriptionTierRepository.findByCreatorIdAndActiveTrue(creator.getId(), pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public SubscriptionTierResponse getTierById(Long tierId) {
        SubscriptionTier tier = subscriptionTierRepository.findById(tierId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription tier not found"));

        return mapToResponse(tier);
    }

    @Transactional
    public SubscriptionTierResponse updateTier(Long creatorId, Long tierId, CreateSubscriptionTierRequest request) {
        SubscriptionTier tier = subscriptionTierRepository.findById(tierId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription tier not found"));

        if (!tier.getCreator().getId().equals(creatorId)) {
            throw new UnauthorizedException("You are not authorized to update this subscription tier");
        }

        tier.setName(request.getName());
        tier.setDescription(request.getDescription());
        tier.setPrice(request.getPrice());
        tier.setCurrency(request.getCurrency());
        tier.setDurationDays(request.getDurationDays());
        tier.setBenefitsJson(serializeBenefits(request.getBenefits()));

        tier = subscriptionTierRepository.save(tier);

        log.info("Updated subscription tier: {}", tier.getName());

        return mapToResponse(tier);
    }

    @Transactional
    public void deleteTier(Long creatorId, Long tierId) {
        SubscriptionTier tier = subscriptionTierRepository.findById(tierId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription tier not found"));

        if (!tier.getCreator().getId().equals(creatorId)) {
            throw new UnauthorizedException("You are not authorized to delete this subscription tier");
        }

        tier.setActive(false);
        subscriptionTierRepository.save(tier);

        log.info("Deactivated subscription tier: {}", tier.getName());
    }

    private SubscriptionTierResponse mapToResponse(SubscriptionTier tier) {
        return SubscriptionTierResponse.builder()
                .id(tier.getId())
                .creatorId(tier.getCreator().getId())
                .creatorUsername(tier.getCreator().getUsername())
                .name(tier.getName())
                .description(tier.getDescription())
                .price(tier.getPrice())
                .currency(tier.getCurrency())
                .durationDays(tier.getDurationDays())
                .benefits(deserializeBenefits(tier.getBenefitsJson()))
                .active(tier.getActive())
                .createdAt(tier.getCreatedAt())
                .build();
    }

    private String serializeBenefits(List<String> benefits) {
        if (benefits == null || benefits.isEmpty()) {
            return "[]";
        }
        try {
            return objectMapper.writeValueAsString(benefits);
        } catch (JsonProcessingException e) {
            log.error("Error serializing benefits", e);
            return "[]";
        }
    }

    private List<String> deserializeBenefits(String benefitsJson) {
        if (benefitsJson == null || benefitsJson.trim().isEmpty()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(benefitsJson, new TypeReference<List<String>>() {});
        } catch (JsonProcessingException e) {
            log.error("Error deserializing benefits", e);
            return new ArrayList<>();
        }
    }
}