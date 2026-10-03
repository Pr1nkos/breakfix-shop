package com.breakfix.shop.auth;

/** Login request payload. */
public record LoginRequest(String username, String password) {
}
