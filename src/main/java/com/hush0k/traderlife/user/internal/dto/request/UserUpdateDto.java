package com.hush0k.traderlife.user.internal.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UserUpdateDto(

        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
        @Schema(description = "New username", example = "hush0k", minLength = 3, maxLength = 50)
        String username,

        @Size(min = 3, max = 50, message = "First name must be between 3 and 50 characters")
        @Schema(description = "First name", example = "John", nullable = true)
        String firstName,

        @Size(min = 3, max = 50, message = "Last name must be between 3 and 50 characters")
        @Schema(description = "Last name", example = "Doe", nullable = true)
        String lastName,

        @Past(message = "Date of birth must be in the past")
        @Schema(description = "Date of birth, must be in the past", example = "1995-04-21", nullable = true)
        LocalDate dateOfBirth

) {}
