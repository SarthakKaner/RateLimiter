package com.sarthak.ratelimiter.exception;

import com.sarthak.ratelimiter.model.enums.RuleType;

public class DuplicateRuleException extends RuntimeException {

    public DuplicateRuleException(RuleType ruleType, String identifier) {
        super("A rule already exists for ruleType=" + ruleType + ", identifier=" + identifier);
    }
}
