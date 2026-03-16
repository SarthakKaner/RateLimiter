package com.sarthak.ratelimiter.service;

import com.sarthak.ratelimiter.model.entity.RateLimitRule;
import com.sarthak.ratelimiter.model.enums.RuleType;
import com.sarthak.ratelimiter.repository.RateLimitRuleRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory cache of active rate limit rules. Provides fast lookup by (RuleType, identifier)
 * with atomic replacement on refresh. Request threads never block on DB.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RuleCacheService {

    private static final int REFRESH_INTERVAL_MS = 30_000;

    private final RateLimitRuleRepository rateLimitRuleRepository;

    /**
     * Cache map. Reference is volatile so readers see the latest replacement after refresh.
     * We never mutate the map in place; we replace the whole reference. Concurrent reads
     * on the map are safe (no writers to the same map instance).
     */
    private volatile Map<RuleCacheKey, RateLimitRule> cache = Map.of();

    @PostConstruct
    public void loadCache() {
        refreshCache();
    }

    @Scheduled(fixedRate = REFRESH_INTERVAL_MS)
    public void refreshCache() {
        try {
            List<RateLimitRule> activeRules = rateLimitRuleRepository.findByActiveTrue();
            Map<RuleCacheKey, RateLimitRule> newCache = new HashMap<>(activeRules.size());
            for (RateLimitRule rule : activeRules) {
                newCache.put(new RuleCacheKey(rule.getRuleType(), rule.getIdentifier()), rule);
            }
            this.cache = newCache;
            log.debug("Rule cache refreshed: {} active rules", newCache.size());
        } catch (Exception e) {
            log.warn("Rule cache refresh failed, keeping previous cache", e);
        }
    }

    /**
     * Lookup a rule by type and identifier. Lock-free read; never blocks on DB.
     */
    public Optional<RateLimitRule> getRule(RuleType ruleType, String identifier) {
        return Optional.ofNullable(cache.get(new RuleCacheKey(ruleType, identifier)));
    }

    /**
     * Triggers an immediate cache refresh. Use after create/update/delete so enforcement
     * sees the latest rules without waiting for the next scheduled refresh.
     */
    public void refreshNow() {
        refreshCache();
    }

    private record RuleCacheKey(RuleType ruleType, String identifier) {}
}
