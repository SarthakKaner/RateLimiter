package com.sarthak.ratelimiter.service;

import com.sarthak.ratelimiter.exception.DuplicateRuleException;
import com.sarthak.ratelimiter.exception.RuleNotFoundException;
import com.sarthak.ratelimiter.model.dto.CreateRuleRequest;
import com.sarthak.ratelimiter.model.dto.RuleResponse;
import com.sarthak.ratelimiter.model.dto.UpdateRuleRequest;
import com.sarthak.ratelimiter.model.entity.RateLimitRule;
import com.sarthak.ratelimiter.model.enums.RuleType;
import com.sarthak.ratelimiter.repository.RateLimitRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminRuleService {

    private final RateLimitRuleRepository rateLimitRuleRepository;
    private final RuleCacheService ruleCacheService;

    @Transactional(readOnly = true)
    public List<RuleResponse> listAllRules() {
        return rateLimitRuleRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public RuleResponse createRule(CreateRuleRequest request) {
        ensureNoDuplicate(request.ruleType(), request.identifier(), null);
        RateLimitRule entity = toEntity(request);
        entity.setActive(true);
        RateLimitRule saved = rateLimitRuleRepository.save(entity);
        ruleCacheService.refreshNow();
        return toResponse(saved);
    }

    @Transactional
    public RuleResponse updateRule(Long id, UpdateRuleRequest request) {
        RateLimitRule existing = rateLimitRuleRepository.findById(id)
                .orElseThrow(() -> new RuleNotFoundException(id));
        ensureNoDuplicate(request.ruleType(), request.identifier(), id);
        applyUpdate(existing, request);
        RateLimitRule saved = rateLimitRuleRepository.save(existing);
        ruleCacheService.refreshNow();
        return toResponse(saved);
    }

    @Transactional
    public void deleteRule(Long id) {
        RateLimitRule rule = rateLimitRuleRepository.findById(id)
                .orElseThrow(() -> new RuleNotFoundException(id));
        rule.setActive(false);
        rateLimitRuleRepository.save(rule);
        ruleCacheService.refreshNow();
    }

    private void ensureNoDuplicate(RuleType ruleType, String identifier, Long excludeId) {
        rateLimitRuleRepository.findByRuleTypeAndIdentifier(ruleType, identifier)
                .filter(r -> excludeId == null || !r.getId().equals(excludeId))
                .ifPresent(r -> {
                    throw new DuplicateRuleException(ruleType, identifier);
                });
    }

    private RateLimitRule toEntity(CreateRuleRequest request) {
        RateLimitRule e = new RateLimitRule();
        e.setRuleType(request.ruleType());
        e.setIdentifier(request.identifier());
        e.setAlgorithmType(request.algorithmType());
        e.setLimitCount(request.limitCount());
        e.setWindowSeconds(request.windowSeconds());
        e.setRefillRate(request.refillRate());
        e.setBucketCapacity(request.bucketCapacity());
        return e;
    }

    private void applyUpdate(RateLimitRule existing, UpdateRuleRequest request) {
        existing.setRuleType(request.ruleType());
        existing.setIdentifier(request.identifier());
        existing.setAlgorithmType(request.algorithmType());
        existing.setLimitCount(request.limitCount());
        existing.setWindowSeconds(request.windowSeconds());
        existing.setRefillRate(request.refillRate());
        existing.setBucketCapacity(request.bucketCapacity());
    }

    private RuleResponse toResponse(RateLimitRule r) {
        return new RuleResponse(
                r.getId(),
                r.getRuleType(),
                r.getIdentifier(),
                r.getAlgorithmType(),
                r.getLimitCount(),
                r.getWindowSeconds(),
                r.getRefillRate(),
                r.getBucketCapacity(),
                r.getActive()
        );
    }
}
