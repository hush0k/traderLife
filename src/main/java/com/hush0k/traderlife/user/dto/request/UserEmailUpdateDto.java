package com.hush0k.traderlife.user.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserEmailUpdateDto(

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        String email

) {}
