package com.scholarsphere.common.error;

import org.springframework.http.HttpStatus;
import java.time.Instant;

public record ApiError(String timestamp, int status, String error, String message, String path) {
    public static ApiError of(HttpStatus s, String message, String path) {
        return new ApiError(Instant.now().toString(), s.value(), s.getReasonPhrase(), message, path);
    }
}
