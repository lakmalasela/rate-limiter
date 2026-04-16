package com.assignment.RateLimiterApplication.limiter;

public interface RateLimiter {
    boolean tryAttempt(String key);
}
