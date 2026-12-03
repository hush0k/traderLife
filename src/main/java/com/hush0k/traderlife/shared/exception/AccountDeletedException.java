package com.hush0k.traderlife.shared.exception;

import lombok.Getter;

/**
 * Thrown when a registration attempt collides with a soft-deleted account.
 * The code lets the frontend offer account restoration.
 */
@Getter
public class AccountDeletedException extends RuntimeException {

    public static final String ACCOUNT_DELETED = "ACCOUNT_DELETED";
    public static final String EMAIL_DELETED = "ACCOUNT_DELETED_EMAIL";
    public static final String USERNAME_DELETED = "ACCOUNT_DELETED_USERNAME";

    private final String code;

    public AccountDeletedException(String code, String message) {
        super(message);
        this.code = code;
    }
}
