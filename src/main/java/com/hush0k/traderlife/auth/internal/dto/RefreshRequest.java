package com.hush0k.traderlife.auth.internal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RefreshRequest(

        @NotBlank(message = "Refresh token is required")
        @Size(max = 64, message = "Refresh token is invalid")
        @Schema(example = "3f9d2c0e-6b1a-4c53-9a77-0d2e8f1b7a44")
        String refreshToken

) {}
