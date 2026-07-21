package com.united.seatplatform.model;

import java.util.List;

public record SeatMapRequest(
        String ChannelId,
        String ChannelName,
        String CurrencyCode,
        String RecordLocator,
        String ProductCode,
        List<FlightSegment> FlightSegments
) {
}