package com.hush0k.traderlife.auth.internal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(

        @NotBlank(message = "Login is required")
        @Size(max = 255, message = "Login is too long")
        @Schema(description = "Email or username", example = "trader@example.com")
        String login,

        @NotBlank(message = "Password is required")
        @Size(max = 128, message = "Password is too long")
        @Schema(format = "password", example = "Passw0rdX")
        String password

) {}
