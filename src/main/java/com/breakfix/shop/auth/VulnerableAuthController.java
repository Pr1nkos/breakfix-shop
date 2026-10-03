package com.breakfix.shop.auth;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Intentionally vulnerable login; the flaws are explained in the README (module 1). */
@RestController
@RequestMapping("/api")
public class VulnerableAuthController {

    private static final int BLOCK_THRESHOLD = 3;

    private final UserStore users;
    private final Map<String, Integer> failuresByIp = new ConcurrentHashMap<>();

    public VulnerableAuthController(UserStore users) {
        this.users = users;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req, HttpServletRequest http) {
        String ip = clientIp(http);

        if (failuresByIp.getOrDefault(ip, 0) >= BLOCK_THRESHOLD) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "You have made too many incorrect login attempts. Please try again later."));
        }

        if (users.verify(req.username(), req.password())) {
            failuresByIp.remove(ip);
            return ResponseEntity.ok(Map.of("message", "Login successful", "user", req.username()));
        }

        failuresByIp.merge(ip, 1, Integer::sum);
        return ResponseEntity.status(401).body(Map.of("error", "Invalid username or password"));
    }

    private String clientIp(HttpServletRequest http) {
        String xff = http.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        return http.getRemoteAddr();
    }
}
