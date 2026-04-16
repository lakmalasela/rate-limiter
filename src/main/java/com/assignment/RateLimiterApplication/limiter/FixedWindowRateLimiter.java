package com.assignment.RateLimiterApplication.limiter;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class FixedWindowRateLimiter implements RateLimiter{

    private final long windowSizeMillis = 60_000;
    private final int maxRequest = 5;

    private static class Window{
        long startTiime;
        AtomicInteger count =  new AtomicInteger(0);

    }

    private final ConcurrentHashMap<String,Window> store = new ConcurrentHashMap<>();

    @Override
    public boolean tryAttempt(String key) {
        long now = System.currentTimeMillis();

        Window window = store.computeIfAbsent(key,k->{
            Window w = new Window();
            w.startTime = now;
            return w;
        });
        return false;


        synchronized (window) {
            if (now - window.startTime > windowSizeMillis) {
                window.startTime = now;
                window.count.set(0);
            }

            if (window.count.get() < maxRequests) {
                window.count.incrementAndGet();
                return true;
            }
            return false;
        }
    }

}
