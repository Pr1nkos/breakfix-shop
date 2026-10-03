package com.breakfix.shop.auth;

import org.springframework.stereotype.Component;

import java.util.Map;

/** In-memory demo users; the target account is carlos. */
@Component
public class UserStore {

    private final Map<String, String> users = Map.of(
            "wiener", "peter",
            "carlos", "montoya",
            "administrator", "admin123"
    );

    public boolean verify(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        String real = users.get(username);
        return real != null && real.equals(password);
    }
}
