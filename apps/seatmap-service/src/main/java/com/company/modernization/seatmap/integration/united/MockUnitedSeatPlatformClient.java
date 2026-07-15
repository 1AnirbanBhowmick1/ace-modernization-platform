package com.company.modernization.seatmap.integration.united;

import com.company.modernization.seatmap.dto.SeatMapRequest;
import com.company.modernization.seatmap.dto.SeatMapResponse;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class MockUnitedSeatPlatformClient implements UnitedSeatPlatformClient {

    @Override
    public SeatMapResponse getSeatMap(SeatMapRequest request) {

        return new SeatMapResponse(
                "SUCCESS",
                "Seat map returned from Mock United Seat Platform",
                UUID.randomUUID().toString()
        );
    }
}