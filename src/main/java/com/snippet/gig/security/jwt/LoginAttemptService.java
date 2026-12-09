package com.snippet.gig.security.jwt;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LoginAttemptService {
    private static final int MAX_FAILURES = 5;
    private static final Duration WINDOW = Duration.ofMinutes(15);
    private static final int CLEANUP_THRESHOLD = 10_000;

    private record Attempts(int count, Instant windowStart) {
        boolean expired() {
            return windowStart.plus(WINDOW).isBefore(Instant.now());
        }
    }

    private final Map<String, Attempts> failures = new ConcurrentHashMap<>();

    public boolean isBlocked(String username) {
        Attempts a = failures.get(key(username));
        return a != null && !a.expired() && a.count() >= MAX_FAILURES;
    }

    public void recordFailure(String username) {
        if (failures.size() > CLEANUP_THRESHOLD) {
            failures.values().removeIf(Attempts::expired);
        }
        failures.merge(key(username), new Attempts(1, Instant.now()),
                (old, fresh) -> old.expired() ? fresh : new Attempts(old.count() + 1, old.windowStart()));
    }

    public void recordSuccess(String username) {
        failures.remove(key(username));
    }

    private String key(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }
}
