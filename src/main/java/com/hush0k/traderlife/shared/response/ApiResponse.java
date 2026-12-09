package com.hush0k.traderlife.shared.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.http.HttpStatus;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(

        Instant timestamp,

        @JsonProperty("status_code")
        int statusCode,

        String error,

        String message,

        String code,

        T body

) {

    public static <T> ApiResponse<T> of(HttpStatus status, String message, T body) {
        return new ApiResponse<>(Instant.now(), status.value(), status.name(), message, null, body);
    }

    public static ApiResponse<Void> error(HttpStatus status, String message, String code) {
        return new ApiResponse<>(Instant.now(), status.value(), status.name(), message, code, null);
    }

    public static <T> ApiResponse<T> ok(T body) {
        return of(HttpStatus.OK, "Success", body);
    }

    public static <T> ApiResponse<T> ok(String message, T body) {
        return of(HttpStatus.OK, message, body);
    }

    public static ApiResponse<Void> ok(String message) {
        return of(HttpStatus.OK, message, null);
    }

    public static <T> ApiResponse<T> created(T body) {
        return of(HttpStatus.CREATED, "Created", body);
    }

    public static <T> ApiResponse<T> error(HttpStatus status, String message) {
        return of(status, message, null);
    }
}
