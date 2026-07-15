package com.company.modernization.seatmap.service;

import com.company.modernization.seatmap.dto.SeatMapRequest;
import com.company.modernization.seatmap.dto.SeatMapResponse;
import com.company.modernization.seatmap.integration.united.UnitedSeatPlatformClient;
import com.company.modernization.seatmap.kafka.KafkaProducerService;
import com.company.modernization.seatmap.kafka.SeatMapEvent;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class SeatMapService {

    private final UnitedSeatPlatformClient unitedSeatPlatformClient;
    private final KafkaProducerService kafkaProducerService;

    public SeatMapService(
            UnitedSeatPlatformClient unitedSeatPlatformClient,
            KafkaProducerService kafkaProducerService
    ) {
        this.unitedSeatPlatformClient = unitedSeatPlatformClient;
        this.kafkaProducerService = kafkaProducerService;
    }

    public SeatMapResponse process(SeatMapRequest request) {

        String correlationId = UUID.randomUUID().toString();

        kafkaProducerService.publish(
                new SeatMapEvent(
                        correlationId,
                        request.flightNumber(),
                        request.departureDate()
                )
        );

        return unitedSeatPlatformClient.getSeatMap(request, correlationId);
    }

}
