package com.sarthak.ratelimiter.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class RateLimitController {

    @GetMapping("/demo")
    public String demo() {
        return "Demo endpoint hit successfully";
    }

    @GetMapping("/login")
    public String login() {
        return "Login endpoint hit successfully";
    }

    @GetMapping("/payment")
    public String payment() {
        return "Payment endpoint hit successfully";
    }
}