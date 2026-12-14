package com.vocab.security;

import org.springframework.stereotype.Component;

@Component
public class LoginRateLimiter {

    public void assertAllowed(String name) {
        throw new UnsupportedOperationException("TDD Red: LoginRateLimiter.assertAllowed not implemented");
    }

    public void onFailure(String name) {
        throw new UnsupportedOperationException("TDD Red: LoginRateLimiter.onFailure not implemented");
    }

    public void onSuccess(String name) {
        throw new UnsupportedOperationException("TDD Red: LoginRateLimiter.onSuccess not implemented");
    }
}
