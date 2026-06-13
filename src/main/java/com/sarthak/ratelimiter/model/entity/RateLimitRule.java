package com.sarthak.ratelimiter.model.entity;

import com.sarthak.ratelimiter.model.enums.AlgorithmType;
import com.sarthak.ratelimiter.model.enums.RuleType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "rate_limit_rules",
        uniqueConstraints = @UniqueConstraint(columnNames = {"ruleType", "identifier"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RateLimitRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RuleType ruleType;

    // Example: USER_ID, API_KEY, etc.
    private String identifier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlgorithmType algorithmType;

    /** Required for SLIDING_WINDOW; null for TOKEN_BUCKET. */
    private Integer limitCount;

    /** Required for SLIDING_WINDOW; null for TOKEN_BUCKET. */
    private Integer windowSeconds;

    // For token bucket
    private Integer refillRate;

    private Integer bucketCapacity;

    @Column(nullable = false)
    private Boolean active;
}