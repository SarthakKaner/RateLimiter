package com.sarthak.ratelimiter.model.dto;

public record RateLimitResult(
        boolean allowed,
        long limit,
        long remaining,
        long resetEpochSeconds
) {}