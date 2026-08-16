package com.miguelAngel.backend.common;

import java.time.LocalDateTime;

public record ErrorResponse(
        LocalDateTime timestamp,
        String path,
        String error,
        String message
) {
}
