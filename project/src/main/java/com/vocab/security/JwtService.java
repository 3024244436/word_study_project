package com.vocab.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-ms}") long expirationMs) {
    }

    public String generate(Long userId, String name) {
        throw new UnsupportedOperationException("TDD Red: JwtService.generate not implemented");
    }

    public Long parseUserId(String token) {
        throw new UnsupportedOperationException("TDD Red: JwtService.parseUserId not implemented");
    }
}
