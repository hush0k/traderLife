package com.hush0k.traderlife.shared.exception;

public class UserAlreadyDeletedException extends RuntimeException {

    public UserAlreadyDeletedException(String message) {
        super(message);
    }
}
