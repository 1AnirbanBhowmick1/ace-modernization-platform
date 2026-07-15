package com.company.modernization.seatmap.integration.united;

import com.company.modernization.seatmap.dto.SeatMapRequest;
import com.company.modernization.seatmap.dto.SeatMapResponse;
import org.springframework.stereotype.Component;

@Component
public class MockUnitedSeatPlatformClient implements UnitedSeatPlatformClient {

    @Override
    public SeatMapResponse getSeatMap(
            SeatMapRequest request,
            String correlationId
    ) {

        return new SeatMapResponse(
                "SUCCESS",
                "Seat map returned from Mock United Seat Platform",
                correlationId
        );

    }

}
