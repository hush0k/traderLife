package com.hush0k.traderlife.auth.internal;

import com.hush0k.traderlife.shared.exception.TooManyRequestsException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;


@Component
class LoginAttemptLimiter {

    private static final int MAX_FAILURES = 5;
    private static final Duration WINDOW = Duration.ofMinutes(15);

    private record Attempts(int failures, Instant windowStart) {}

    private final ConcurrentHashMap<String, Attempts> attempts = new ConcurrentHashMap<>();

    void checkAllowed(String key) {
        Attempts a = attempts.get(key);
        if (a != null && !expired(a) && a.failures() >= MAX_FAILURES) {
            throw new TooManyRequestsException("Too many failed login attempts. Try again later");
        }
    }

    void recordFailure(String key) {
        Instant now = Instant.now();
        attempts.merge(key, new Attempts(1, now),
                (old, ignored) -> expired(old) ? new Attempts(1, now) : new Attempts(old.failures() + 1, old.windowStart()));
    }

    void reset(String key) {
        attempts.remove(key);
    }

    @Scheduled(fixedDelay = 600_000)
    void purge() {
        attempts.values().removeIf(this::expired);
    }

    private boolean expired(Attempts a) {
        return a.windowStart().plus(WINDOW).isBefore(Instant.now());
    }
}
