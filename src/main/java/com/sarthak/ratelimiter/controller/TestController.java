package com.sarthak.ratelimiter.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import redis.clients.jedis.JedisPool;

@RestController
@RequestMapping("/test")
public class TestController {

    private final JedisPool jedisPool;

    public TestController(JedisPool jedisPool) {
        this.jedisPool = jedisPool;
    }

    @GetMapping("/redis")
    public String testRedis() {
        try (var jedis = jedisPool.getResource()) {
            jedis.set("hello", "world");
            return jedis.get("hello");
        }
    }
}