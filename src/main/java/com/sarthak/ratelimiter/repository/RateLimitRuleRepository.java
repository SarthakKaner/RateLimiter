package com.sarthak.ratelimiter.repository;

import com.sarthak.ratelimiter.model.entity.RateLimitRule;
import com.sarthak.ratelimiter.model.enums.RuleType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RateLimitRuleRepository extends JpaRepository<RateLimitRule, Long> {

    Optional<RateLimitRule> findByRuleTypeAndIdentifierAndActiveTrue(
            RuleType ruleType,
            String identifier
    );

    List<RateLimitRule> findByActiveTrue();

    Optional<RateLimitRule> findByRuleTypeAndIdentifier(
            RuleType ruleType,
            String identifier
    );
}