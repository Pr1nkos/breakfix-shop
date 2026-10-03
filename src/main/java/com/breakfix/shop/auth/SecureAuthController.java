package com.breakfix.shop.auth;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Hardened login; the rationale is in the README (module 1, Blue). */
@RestController
@RequestMapping("/api/secure")
public class SecureAuthController {

    private static final int MAX_ATTEMPTS = 3;
    private static final long WINDOW_MS = 60_000L;

    private final UserStore users;
    private final Map<String, Attempts> byUser = new ConcurrentHashMap<>();

    public SecureAuthController(UserStore users) {
        this.users = users;
    }

    private record Attempts(int count, long firstAt) {
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        String user = req.username() == null ? "" : req.username();
        long now = System.currentTimeMillis();

        Attempts a = byUser.get(user);
        if (a != null && a.count() >= MAX_ATTEMPTS && now - a.firstAt() < WINDOW_MS) {
            return ResponseEntity.status(429)
                    .body(Map.of("error", "Account temporarily locked. Try again later."));
        }

        if (users.verify(req.username(), req.password())) {
            byUser.remove(user);
            return ResponseEntity.ok(Map.of("message", "Login successful", "user", req.username()));
        }

        byUser.compute(user, (k, v) -> {
            if (v == null || now - v.firstAt() >= WINDOW_MS) {
                return new Attempts(1, now);
            }
            return new Attempts(v.count() + 1, v.firstAt());
        });
        return ResponseEntity.status(401).body(Map.of("error", "Invalid username or password"));
    }
}
