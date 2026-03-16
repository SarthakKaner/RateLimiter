package com.sarthak.ratelimiter.model.dto;

import com.sarthak.ratelimiter.model.enums.AlgorithmType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validates rule request fields according to algorithm type:
 * - SLIDING_WINDOW: limitCount and windowSeconds required; bucketCapacity and refillRate must be null.
 * - TOKEN_BUCKET: bucketCapacity and refillRate required; limitCount and windowSeconds must be null.
 */
public class RuleRequestValidator implements ConstraintValidator<ValidRuleByAlgorithm, Object> {

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        AlgorithmType algorithmType = getAlgorithmType(value);
        if (algorithmType == null) {
            return true;
        }
        if (algorithmType == AlgorithmType.SLIDING_WINDOW) {
            return isSlidingWindowValid(value, context);
        }
        if (algorithmType == AlgorithmType.TOKEN_BUCKET) {
            return isTokenBucketValid(value, context);
        }
        return true;
    }

    private boolean isSlidingWindowValid(Object value, ConstraintValidatorContext context) {
        Integer limitCount = getLimitCount(value);
        Integer windowSeconds = getWindowSeconds(value);
        Integer bucketCapacity = getBucketCapacity(value);
        Integer refillRate = getRefillRate(value);
        if (limitCount == null || windowSeconds == null) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "SLIDING_WINDOW requires limitCount and windowSeconds to be non-null"
            ).addConstraintViolation();
            return false;
        }
        if (bucketCapacity != null || refillRate != null) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "SLIDING_WINDOW requires bucketCapacity and refillRate to be null"
            ).addConstraintViolation();
            return false;
        }
        return true;
    }

    private boolean isTokenBucketValid(Object value, ConstraintValidatorContext context) {
        Integer bucketCapacity = getBucketCapacity(value);
        Integer refillRate = getRefillRate(value);
        Integer limitCount = getLimitCount(value);
        Integer windowSeconds = getWindowSeconds(value);
        if (bucketCapacity == null || refillRate == null) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "TOKEN_BUCKET requires bucketCapacity and refillRate to be non-null"
            ).addConstraintViolation();
            return false;
        }
        if (limitCount != null || windowSeconds != null) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "TOKEN_BUCKET requires limitCount and windowSeconds to be null"
            ).addConstraintViolation();
            return false;
        }
        return true;
    }

    private static AlgorithmType getAlgorithmType(Object value) {
        return switch (value) {
            case CreateRuleRequest r -> r.algorithmType();
            case UpdateRuleRequest r -> r.algorithmType();
            default -> null;
        };
    }

    private static Integer getLimitCount(Object value) {
        return switch (value) {
            case CreateRuleRequest r -> r.limitCount();
            case UpdateRuleRequest r -> r.limitCount();
            default -> null;
        };
    }

    private static Integer getWindowSeconds(Object value) {
        return switch (value) {
            case CreateRuleRequest r -> r.windowSeconds();
            case UpdateRuleRequest r -> r.windowSeconds();
            default -> null;
        };
    }

    private static Integer getBucketCapacity(Object value) {
        return switch (value) {
            case CreateRuleRequest r -> r.bucketCapacity();
            case UpdateRuleRequest r -> r.bucketCapacity();
            default -> null;
        };
    }

    private static Integer getRefillRate(Object value) {
        return switch (value) {
            case CreateRuleRequest r -> r.refillRate();
            case UpdateRuleRequest r -> r.refillRate();
            default -> null;
        };
    }
}
