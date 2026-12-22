package com.example.beautysalon.exception;

import java.time.LocalDateTime;

public record ErrorDto(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String solution
) {
}
