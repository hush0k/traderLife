package com.hush0k.traderlife.user.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record UserCreateDto(

        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
        String username,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        String email,

        @NotBlank(message = "Password is required")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{12,64}$",
                message = "Password must be 12-64 characters and contain a lowercase letter, an uppercase letter and a digit"
        )
        String password,

        @NotBlank(message = "Password confirmation is required")
        String confirmPassword,

        @Size(min = 3, max = 50, message = "First name must be between 3 and 50 characters")
        String firstName,

        @Size(min = 3, max = 50, message = "Last name must be between 3 and 50 characters")
        String lastName,

        @Past(message = "Date of birth must be in the past")
        LocalDate dateOfBirth

) {

    @AssertTrue(message = "Passwords do not match")
    public boolean isPasswordsMatch() {
        return password != null && password.equals(confirmPassword);
    }
}
