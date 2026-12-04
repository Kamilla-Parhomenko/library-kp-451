package com.example.demo.library.model.dto.auth;

public record LoginResponse(
        String username,
        String token
) {
}
