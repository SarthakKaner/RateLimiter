package com.sarthak.ratelimiter.model.dto;

import com.sarthak.ratelimiter.model.enums.AlgorithmType;
import com.sarthak.ratelimiter.model.enums.RuleType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for updating a rate limit rule.
 * Validation: algorithm-specific fields are enforced by {@link RuleRequestValidator}.
 */
@Valid
@ValidRuleByAlgorithm
public record UpdateRuleRequest(
        @NotNull(message = "ruleType is required")
        RuleType ruleType,

        @NotBlank(message = "identifier is required and must not be blank")
        String identifier,

        @NotNull(message = "algorithmType is required")
        AlgorithmType algorithmType,

        Integer limitCount,
        Integer windowSeconds,
        Integer refillRate,
        Integer bucketCapacity
) {}
