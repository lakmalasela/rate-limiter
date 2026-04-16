package com.assignment.RateLimiterApplication.service;

import com.assignment.RateLimiterApplication.limiter.RateLimiter;
import com.assignment.RateLimiterApplication.limiter.TokenBucketRateLimiter;

public class RateLimiterService {

    private final RateLimiter rateLimiter;

    public RateLimiterService(TokenBucketRateLimiter tokenBucketRateLimiter) {
        this.rateLimiter = tokenBucketRateLimiter;
    }

    public boolean allowRequest(String key) {
        return rateLimiter.tryAttempt(key);
    }
}
