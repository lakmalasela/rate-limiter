package com.assignment.RateLimiterApplication;

import com.assignment.RateLimiterApplication.service.RateLimiterService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@SpringBootTest
public class ConcurrencyTest {
    @Autowired
    private RateLimiterService rateLimiterService;

    @Test
    void testConcurrentAccess() throws InterruptedException {

        int threads = 50;
        ExecutorService executor = Executors.newFixedThreadPool(threads);

        AtomicInteger success = new AtomicInteger();

        for (int i = 0; i < threads; i++) {
            executor.submit(() -> {
                if (rateLimiterService.allowRequest("user1")) {
                    success.incrementAndGet();
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        Assertions.assertTrue(success.get() <= 10);
    }
}
