package com.vocab.security;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LoginRateLimiter {

    private static final int MAX_FAILS = 8;
    private static final long LOCK_MS = 5 * 60 * 1000L;

    private static final class Entry {
        int fails;
        long lockedUntil;
    }

    private final Map<String, Entry> attempts = new ConcurrentHashMap<>();

    private String normalizeKey(String name) {
        return name == null ? "" : name.trim().toLowerCase();
    }

    public void assertAllowed(String name) {
        Entry entry = attempts.get(normalizeKey(name));
        if (entry != null && entry.lockedUntil > System.currentTimeMillis()) {
            long remainingSeconds = (entry.lockedUntil - System.currentTimeMillis()) / 1000 + 1;
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Too many failed attempts. Try again in " + remainingSeconds + "s.");
        }
    }

    public void onFailure(String name) {
        Entry entry = attempts.computeIfAbsent(normalizeKey(name), k -> new Entry());
        entry.fails++;
        if (entry.fails >= MAX_FAILS) {
            entry.lockedUntil = System.currentTimeMillis() + LOCK_MS;
            entry.fails = 0;
        }
    }

    public void onSuccess(String name) {
        attempts.remove(normalizeKey(name));
    }
}
