package com.company.modernization.seatmap.kafka;

public record SeatMapEvent(

        String eventType,
        String flightNumber,
        String correlationId

) {
}