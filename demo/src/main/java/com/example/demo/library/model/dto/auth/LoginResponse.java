package com.example.demo.library.model.dto.auth;

public record LoginResponse(
        String token,
        String tokenType,
        String refreshToken
) {
}
