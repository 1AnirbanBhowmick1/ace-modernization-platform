package com.company.modernization.seatmap.kafka;

public record SeatMapEvent(

        String correlationId,
        String flightNumber,
        String departureDate

) {
}
