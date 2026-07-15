package com.company.modernization.seatmap.dto;

import jakarta.validation.constraints.NotBlank;

public record SeatMapRequest(

        @NotBlank
        String flightNumber,

        @NotBlank
        String departureDate

) {
}
