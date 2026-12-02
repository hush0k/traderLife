package com.hush0k.traderlife.user.internal.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UserPasswordUpdateDto(

        @NotBlank(message = "Old password is required")
        @Schema(description = "Current password", example = "Passw0rdX", format = "password")
        String oldPassword,

        @NotBlank(message = "New password is required")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,64}$",
                message = "Password must be 8-64 characters and contain a lowercase letter, an uppercase letter and a" +
                        " digit"
        )
        @Schema(description = "8-64 chars, lowercase + uppercase + digit; must differ from old", example = "NewPassw0rd1", format = "password")
        String newPassword,

        @NotBlank(message = "Password confirmation is required")
        @Schema(description = "Must equal newPassword", example = "NewPassw0rd1", format = "password")
        String confirmNewPassword

) {

    @JsonIgnore
    @AssertTrue(message = "Passwords do not match")
    public boolean isPasswordsMatch() {
        return newPassword != null && newPassword.equals(confirmNewPassword);
    }

    @JsonIgnore
    @AssertTrue(message = "New password must differ from the old password")
    public boolean isNewPasswordDifferent() {
        return newPassword == null || !newPassword.equals(oldPassword);
    }
}
