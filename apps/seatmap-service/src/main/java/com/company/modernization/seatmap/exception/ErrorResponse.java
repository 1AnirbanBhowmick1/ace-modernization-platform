package com.company.modernization.seatmap.exception;

public record ErrorResponse(
        String status,
        String message
) {
}
