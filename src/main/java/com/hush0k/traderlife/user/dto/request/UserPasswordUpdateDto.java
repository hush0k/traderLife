package com.hush0k.traderlife.user.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UserPasswordUpdateDto(

        @NotBlank(message = "Old password is required")
        String oldPassword,

        @NotBlank(message = "New password is required")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{12,64}$",
                message = "Password must be 12-64 characters and contain a lowercase letter, an uppercase letter and a digit"
        )
        String newPassword,

        @NotBlank(message = "Password confirmation is required")
        String confirmNewPassword

) {

    @AssertTrue(message = "Passwords do not match")
    public boolean isPasswordsMatch() {
        return newPassword != null && newPassword.equals(confirmNewPassword);
    }

    @AssertTrue(message = "New password must differ from the old password")
    public boolean isNewPasswordDifferent() {
        return newPassword == null || !newPassword.equals(oldPassword);
    }
}
