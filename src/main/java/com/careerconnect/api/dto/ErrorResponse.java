package com.careerconnect.api.dto;

import java.time.LocalDateTime;

/** Standard error contract, section 7.4. */
public record ErrorResponse(LocalDateTime timestamp, int status, String code, String message, String path) {
    public static ErrorResponse of(int status, String code, String message, String path) {
        return new ErrorResponse(LocalDateTime.now(), status, code, message, path);
    }
}
