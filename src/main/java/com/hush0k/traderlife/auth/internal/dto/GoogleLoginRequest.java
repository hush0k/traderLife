package com.hush0k.traderlife.auth.internal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GoogleLoginRequest(

        @NotBlank(message = "Google ID token is required")
        @Size(max = 4096, message = "Google ID token is too long")
        @Schema(description = "ID token (JWT) obtained from Google Sign-In on the client")
        String idToken

) {}
