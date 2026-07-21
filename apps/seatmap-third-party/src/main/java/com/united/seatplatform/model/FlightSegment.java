package com.united.seatplatform.model;

public record FlightSegment(
        Airport DepartureAirport,
        Airport ArrivalAirport,
        String DepartureDateTime,
        String MarketingAirlineCode,
        String OperatingAirlineCode,
        Integer FlightNumber,
        Integer OperatingFlightNumber,
        String ClassOfService,
        String Pricing
) {
}