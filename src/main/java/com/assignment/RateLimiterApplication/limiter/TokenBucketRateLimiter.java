package com.assignment.RateLimiterApplication.limiter;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class TokenBucketRateLimiter implements RateLimiter{

    private final int capacity = 10;
    private final double refillRatePerMillis = 0.01;

    private static class Bucket {
        double tokens;
        long lastRefillTime;
    }

    private final ConcurrentHashMap<String, Bucket> store = new ConcurrentHashMap<>();


    @Override
    public boolean tryAttempt(String key) {
        long now = System.currentTimeMillis();

        Bucket bucket = store.computeIfAbsent(key, k -> {
            Bucket b = new Bucket();
            b.tokens = capacity;
            b.lastRefillTime = now;
            return b;
        });

        synchronized (bucket) {
            long timePassed = now - bucket.lastRefillTime;
            double tokensToAdd = timePassed * refillRatePerMillis;

            bucket.tokens = Math.min(capacity, bucket.tokens + tokensToAdd);
            bucket.lastRefillTime = now;

            if (bucket.tokens >= 1) {
                bucket.tokens -= 1;
                return true;
            }

            return false;
        }
    }
}
