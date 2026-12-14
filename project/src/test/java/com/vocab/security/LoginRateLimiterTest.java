package com.vocab.security;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

class LoginRateLimiterTest {

    @Test
    void locksAccountAfterEightConsecutiveFailures_andClearsOnSuccess() {
        LoginRateLimiter limiter = new LoginRateLimiter();

        for (int i = 0; i < 7; i++) {
            assertDoesNotThrow(() -> limiter.assertAllowed("Alice"));
            limiter.onFailure("Alice");
        }
        assertDoesNotThrow(() -> limiter.assertAllowed("alice"));
        limiter.onFailure("alice");

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> limiter.assertAllowed("alice"));
        assertEquals(HttpStatus.TOO_MANY_REQUESTS, ex.getStatus());

        limiter.onSuccess("bob");
        assertDoesNotThrow(() -> limiter.assertAllowed("bob"));
    }
}
