package com.sarthak.ratelimiter.model.dto;

import com.sarthak.ratelimiter.model.enums.AlgorithmType;
import com.sarthak.ratelimiter.model.enums.RuleType;

import java.util.Objects;

public record RuleResponse(
        Long id,
        RuleType ruleType,
        String identifier,
        AlgorithmType algorithmType,
        Integer limitCount,
        Integer windowSeconds,
        Integer refillRate,
        Integer bucketCapacity,
        Boolean active
) {
    public RuleResponse {
        Objects.requireNonNull(id);
        Objects.requireNonNull(ruleType);
        Objects.requireNonNull(identifier);
        Objects.requireNonNull(algorithmType);
        Objects.requireNonNull(active);
    }
}
