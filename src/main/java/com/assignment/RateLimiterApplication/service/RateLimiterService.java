package com.assignment.RateLimiterApplication.service;

import com.assignment.RateLimiterApplication.limiter.RateLimiter;
import com.assignment.RateLimiterApplication.limiter.TokenBucketRateLimiter;
import org.springframework.stereotype.Service;

@Service
public class RateLimiterService {

    private final RateLimiter rateLimiter;

    public RateLimiterService(TokenBucketRateLimiter tokenBucketRateLimiter) {
        this.rateLimiter = tokenBucketRateLimiter;
    }

    public boolean allowRequest(String key) {
        return rateLimiter.tryAttempt(key);
    }
}
