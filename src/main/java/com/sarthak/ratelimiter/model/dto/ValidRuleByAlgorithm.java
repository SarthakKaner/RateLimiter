package com.sarthak.ratelimiter.model.dto;

import jakarta.validation.Constraint;

import java.lang.annotation.*;

@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = RuleRequestValidator.class)
@Documented
public @interface ValidRuleByAlgorithm {
    String message() default "Rule fields must match algorithm type (SLIDING_WINDOW or TOKEN_BUCKET)";
    Class<?>[] groups() default {};
    Class<?>[] payload() default {};
}
