package com.company.modernization.seatmap.service;

import com.company.modernization.seatmap.dto.SeatMapRequest;
import com.company.modernization.seatmap.dto.SeatMapResponse;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class SeatMapService {

    public SeatMapResponse process(SeatMapRequest request) {

        return new SeatMapResponse(
                "SUCCESS",
                "SeatMap request received",
                UUID.randomUUID().toString()
        );

    }

}
