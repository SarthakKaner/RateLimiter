package com.sarthak.ratelimiter.model.enums;

/**
 * Enum defining fallback behavior when the rate limiter service (Redis)
 * is unavailable.
 */
public enum FallbackMode {
    /**
     * FAIL_OPEN mode: If the rate limiter service is down, allow the request to
     * proceed without rate limiting.
     * Useful when availability is prioritized over strict rate limiting.
     */
    FAIL_OPEN,

    /**
     * FAIL_CLOSED mode: If the rate limiter service is down, reject the request.
     * Useful when strict rate limiting and security are prioritized over
     * availability.
     */
    FAIL_CLOSED
}
