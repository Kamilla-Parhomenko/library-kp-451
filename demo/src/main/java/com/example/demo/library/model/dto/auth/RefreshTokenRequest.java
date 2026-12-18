package com.example.demo.library.model.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RefreshTokenRequest (

        @Schema(description = "refresh token")
        @NotBlank
        @Size(max = 120) String refreshtoken)
{}
