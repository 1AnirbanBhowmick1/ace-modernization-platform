package com.company.modernization.seatmap.integration.united;

import com.company.modernization.seatmap.dto.SeatMapRequest;
import com.company.modernization.seatmap.dto.SeatMapResponse;

public interface UnitedSeatPlatformClient {

    SeatMapResponse getSeatMap(
            SeatMapRequest request,
            String correlationId
    );

}