package com.assignment.RateLimiterApplication;

import com.assignment.RateLimiterApplication.service.RateLimiterService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class RateLimiterTest {

    @Autowired
    private RateLimiterService rateLimiterService;

    @Test
    void testLimitExceeded() {
        String key = "user1";
        int allowed = 0;

        for (int i = 0; i < 20; i++) {
            if (rateLimiterService.allowRequest(key)) {
                allowed++;
            }
        }

        Assertions.assertTrue(allowed <= 10);
    }
}
