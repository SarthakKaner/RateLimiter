package com.sarthak.ratelimiter.service;

import com.sarthak.ratelimiter.model.dto.RateLimitResult;
import com.sarthak.ratelimiter.model.entity.RateLimitRule;
import com.sarthak.ratelimiter.model.enums.AlgorithmType;
import com.sarthak.ratelimiter.model.enums.FallbackMode;
import com.sarthak.ratelimiter.model.enums.RuleType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RateLimiterService {

    /** Prefix for token bucket keys (hash state). Sliding window uses "rl:" for backward compatibility. */
    private static final String REDIS_KEY_PREFIX_TOKEN_BUCKET = "rl:tb:";

    private final RuleCacheService ruleCacheService;
    private final SlidingWindowRateLimiter slidingWindowRateLimiter;
    private final TokenBucketRateLimiter tokenBucketRateLimiter;

    @Value("${gatekeeper.fallback-mode:FAIL_OPEN}")
    private FallbackMode fallbackMode;

    public RateLimitResult isAllowed(String userId, String ip, String path) {

        List<RateLimitRule> rulesToApply = new ArrayList<>();

        // USER rule
        if (userId != null && !userId.isBlank()) {
            String userIdentifier = userId + ":" + path;
            ruleCacheService.getRule(RuleType.USER, userIdentifier).ifPresent(rulesToApply::add);
        }

        // IP rule
        String ipIdentifier = ip + ":" + path;
        ruleCacheService.getRule(RuleType.IP, ipIdentifier).ifPresent(rulesToApply::add);

        // GLOBAL rule
        ruleCacheService.getRule(RuleType.GLOBAL, path).ifPresent(rulesToApply::add);

        RateLimitResult lastResult = null;

        try {
            for (RateLimitRule rule : rulesToApply) {
                RateLimitResult result = evaluateRule(rule);
                lastResult = result;

                if (!result.allowed()) {
                    return result; // immediately return blocking rule
                }
            }
        } catch (redis.clients.jedis.exceptions.JedisException e) {
            log.warn("Redis unavailable, applying fallback mode: {}", fallbackMode, e);
            boolean allowed = (fallbackMode == FallbackMode.FAIL_OPEN);
            return new RateLimitResult(allowed, 0, 0, 0);
        }

        // If no rules matched at all
        if (lastResult == null) {
            return new RateLimitResult(true, 0, 0, 0);
        }

        return lastResult;
    }

    private RateLimitResult evaluateRule(RateLimitRule rule) {
        if (rule.getAlgorithmType() == AlgorithmType.TOKEN_BUCKET) {
            Integer capacity = rule.getBucketCapacity();
            Integer refillRate = rule.getRefillRate();
            if (capacity == null || refillRate == null) {
                throw new IllegalStateException(
                        "TOKEN_BUCKET rule " + rule.getId() + " must have bucketCapacity and refillRate set");
            }
            String redisKey = REDIS_KEY_PREFIX_TOKEN_BUCKET + rule.getRuleType() + ":" + rule.getIdentifier();
            return tokenBucketRateLimiter.isAllowed(redisKey, capacity, refillRate.doubleValue());
        }

        // SLIDING_WINDOW (default)
        String redisKey = "rl:" + rule.getRuleType() + ":" + rule.getIdentifier();
        return slidingWindowRateLimiter.isAllowed(redisKey, rule.getLimitCount(), rule.getWindowSeconds());
    }

}