package com.company.modernization.seatmap.service;

import com.company.modernization.seatmap.dto.SeatMapRequest;
import com.company.modernization.seatmap.dto.SeatMapResponse;
import com.company.modernization.seatmap.integration.united.UnitedSeatPlatformClient;
import org.springframework.stereotype.Service;

@Service
public class SeatMapService {

    private final UnitedSeatPlatformClient unitedClient;

    public SeatMapService(UnitedSeatPlatformClient unitedClient) {
        this.unitedClient = unitedClient;
    }

    public SeatMapResponse process(SeatMapRequest request) {

        return unitedClient.getSeatMap(request);

    }
}