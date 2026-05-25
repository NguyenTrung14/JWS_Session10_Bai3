package com.example.demo.jws_session10_bai3.dto;

import java.time.LocalDateTime;

public record ApiErrorResponse(int status, String message, LocalDateTime timestamp) {

    public static ApiErrorResponse of(int status, String message) {
        return new ApiErrorResponse(status, message, LocalDateTime.now());
    }
}
