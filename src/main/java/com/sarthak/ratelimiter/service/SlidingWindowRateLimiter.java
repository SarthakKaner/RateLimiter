package com.sarthak.ratelimiter.service;

import com.sarthak.ratelimiter.model.dto.RateLimitResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SlidingWindowRateLimiter {

    private final JedisPool jedisPool;

    private static final String SLIDING_WINDOW_LUA = """
        local key = KEYS[1]
        local limit = tonumber(ARGV[1])
        local window = tonumber(ARGV[2])
        local now = tonumber(ARGV[3])

        local window_start = now - window

        redis.call("ZREMRANGEBYSCORE", key, 0, window_start)

        local current_count = redis.call("ZCARD", key)

        if current_count >= limit then
            return {0, current_count, window_start + window}
        end

        redis.call("ZADD", key, now, now .. "-" .. math.random())
        redis.call("EXPIRE", key, window)

        return {1, current_count + 1, window_start + window}
    """;

    public RateLimitResult isAllowed(String key, int limit, int windowSeconds) {

        long now = Instant.now().getEpochSecond();

        try (Jedis jedis = jedisPool.getResource()) {

            Object rawResult = jedis.eval(
                    SLIDING_WINDOW_LUA,
                    1,
                    key,
                    String.valueOf(limit),
                    String.valueOf(windowSeconds),
                    String.valueOf(now)
            );

            @SuppressWarnings("unchecked")
            List<Long> luaResult = (List<Long>) rawResult;

            boolean allowed = luaResult.get(0) == 1;
            long currentCount = luaResult.get(1);
            long resetTime = luaResult.get(2);

            long remaining = Math.max(0, limit - currentCount);

            return new RateLimitResult(
                    allowed,
                    limit,
                    remaining,
                    resetTime
            );
        }
    }
}