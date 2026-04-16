package com.assignment.RateLimiterApplication.controller;

import com.assignment.RateLimiterApplication.service.RateLimiterService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class RateLimitController {
    private final RateLimiterService rateLimiterService;

    public RateLimitController(RateLimiterService rateLimiterService) {
        this.rateLimiterService = rateLimiterService;
    }

    @GetMapping("/hello")
    public ResponseEntity<String> hello(
            @RequestHeader("X-User-Id") String userId) {

        if (!rateLimiterService.allowRequest(userId)) {
            return ResponseEntity.status(429)
                    .header("Retry-After", "10")
                    .body("Too Many Requests");
        }

        return ResponseEntity.ok("Hello " + userId);
    }
}
