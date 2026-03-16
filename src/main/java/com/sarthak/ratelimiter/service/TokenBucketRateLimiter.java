package com.sarthak.ratelimiter.service;

import com.sarthak.ratelimiter.model.dto.RateLimitResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.time.Instant;
import java.util.List;

/**
 * Token bucket rate limiter using Redis hash + Lua for atomic refill and consume.
 * <p>
 * Redis key design: hash at {@code rl:tb:{ruleType}:{identifier}} with fields:
 * <ul>
 *   <li>{@code tokens} – current token count (double as string)</li>
 *   <li>{@code last_refill} – last refill time (epoch seconds)</li>
 * </ul>
 * TTL is set on the key to expire idle buckets and avoid memory leaks.
 */
@Service
@RequiredArgsConstructor
public class TokenBucketRateLimiter {

    private final JedisPool jedisPool;

    /**
     * TTL for idle bucket keys (24 hours). After no requests for this period, the key is removed.
     */
    private static final int KEY_TTL_SECONDS = 86400;

    private static final String TOKEN_BUCKET_LUA = """
        local key = KEYS[1]
        local now = tonumber(ARGV[1])
        local capacity = tonumber(ARGV[2])
        local refill_rate = tonumber(ARGV[3])
        local ttl = tonumber(ARGV[4])

        local tokens_str = redis.call('HGET', key, 'tokens')
        local last_refill_str = redis.call('HGET', key, 'last_refill')

        local tokens
        local last_refill

        if tokens_str == false or tokens_str == nil or last_refill_str == false or last_refill_str == nil then
          tokens = capacity
          last_refill = now
        else
          tokens = tonumber(tokens_str)
          last_refill = tonumber(last_refill_str)
          local elapsed = now - last_refill
          if elapsed > 0 and refill_rate > 0 then
            tokens = math.min(capacity, tokens + elapsed * refill_rate)
          end
          last_refill = now
        end

        local allowed = 0
        if tokens >= 1 then
          tokens = tokens - 1
          allowed = 1
        end

        local remaining = math.floor(tokens)

        local reset_epoch = now
        if refill_rate > 0 and tokens < capacity then
          local seconds_until_full = (capacity - tokens) / refill_rate
          reset_epoch = now + math.ceil(seconds_until_full)
        end

        redis.call('HSET', key, 'tokens', tostring(tokens), 'last_refill', tostring(last_refill))
        redis.call('EXPIRE', key, ttl)

        return { allowed, remaining, reset_epoch }
        """;

    /**
     * Checks if a request is allowed and consumes one token if so.
     *
     * @param key            Redis key for this bucket (e.g. rl:tb:USER:user1:/api)
     * @param bucketCapacity max tokens in the bucket
     * @param refillRate     tokens added per second
     * @return RateLimitResult with allowed, limit (capacity), remaining, reset time
     */
    public RateLimitResult isAllowed(String key, int bucketCapacity, double refillRate) {
        long now = Instant.now().getEpochSecond();

        try (Jedis jedis = jedisPool.getResource()) {
            Object rawResult = jedis.eval(
                    TOKEN_BUCKET_LUA,
                    1,
                    key,
                    String.valueOf(now),
                    String.valueOf(bucketCapacity),
                    String.valueOf(refillRate),
                    String.valueOf(KEY_TTL_SECONDS)
            );

            @SuppressWarnings("unchecked")
            List<?> luaResult = (List<?>) rawResult;

            boolean allowed = toLong(luaResult.get(0)) == 1;
            long remaining = toLong(luaResult.get(1));
            long resetEpochSeconds = toLong(luaResult.get(2));

            return new RateLimitResult(
                    allowed,
                    bucketCapacity,
                    remaining,
                    resetEpochSeconds
            );
        }
    }

    private static long toLong(Object o) {
        if (o instanceof Number n) {
            return n.longValue();
        }
        return Long.parseLong(String.valueOf(o));
    }
}
