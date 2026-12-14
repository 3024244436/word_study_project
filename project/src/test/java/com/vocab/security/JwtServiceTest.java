package com.vocab.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService("vocab-test-secret-key-at-least-32-bytes-long", 3600_000L);
    }

    @Test
    void generateAndParseUserId_roundTrips() {
        String token = jwtService.generate(42L, "alice");
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertEquals(42L, jwtService.parseUserId(token));
    }

    @Test
    void parseUserId_rejectsTamperedToken() {
        String token = jwtService.generate(42L, "alice");
        String tampered = token.substring(0, token.length() - 2) + "xx";
        assertThrows(RuntimeException.class, () -> jwtService.parseUserId(tampered));
    }
}
