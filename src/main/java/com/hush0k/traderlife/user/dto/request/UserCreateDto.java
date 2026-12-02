package com.hush0k.traderlife.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record UserCreateDto(

        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
        @Schema(description = "Unique username", example = "hush0k", minLength = 3, maxLength = 50)
        String username,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        @Schema(description = "Unique email (case-insensitive)", example = "trader@example.com")
        String email,

        @NotBlank(message = "Password is required")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,64}$",
                message = "Password must be 8-64 characters and contain a lowercase letter, an uppercase letter and a" +
                        " digit"
        )
        @Schema(description = "8-64 chars, at least one lowercase, one uppercase and one digit", example = "Passw0rdX", format = "password")
        String password,

        @NotBlank(message = "Password confirmation is required")
        @Schema(description = "Must equal password", example = "Passw0rdX", format = "password")
        String confirmPassword,

        @Size(min = 3, max = 50, message = "First name must be between 3 and 50 characters")
        @Schema(description = "First name (optional)", example = "John", nullable = true)
        String firstName,

        @Size(min = 3, max = 50, message = "Last name must be between 3 and 50 characters")
        @Schema(description = "Last name (optional)", example = "Doe", nullable = true)
        String lastName,

        @Past(message = "Date of birth must be in the past")
        @Schema(description = "Date of birth, must be in the past (optional)", example = "1995-04-21", nullable = true)
        LocalDate dateOfBirth

) {

    @JsonIgnore
    @AssertTrue(message = "Passwords do not match")
    public boolean isPasswordsMatch() {
        return password != null && password.equals(confirmPassword);
    }
}
