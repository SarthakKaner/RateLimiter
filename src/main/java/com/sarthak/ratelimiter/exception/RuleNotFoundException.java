package com.sarthak.ratelimiter.exception;

public class RuleNotFoundException extends RuntimeException {

    public RuleNotFoundException(Long id) {
        super("Rate limit rule not found: id=" + id);
    }
}
