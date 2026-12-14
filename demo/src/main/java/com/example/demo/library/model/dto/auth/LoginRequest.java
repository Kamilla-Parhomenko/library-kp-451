package com.example.demo.library.model.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {

    @NotBlank
    @Schema(description = "username", example = "nihilxsan_X_X")
    private String username;
    @NotBlank
    private String password;
}
