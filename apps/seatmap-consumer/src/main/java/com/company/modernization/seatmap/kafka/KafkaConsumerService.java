package com.company.modernization.seatmap.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    private static final Logger log =
            LoggerFactory.getLogger(KafkaConsumerService.class);

    @KafkaListener(
            topics = "seatmap.requested",
            groupId = "seatmap-service"
    )
    public void consume(SeatMapEvent event) {

        log.info("========================================");
        log.info("SeatMap Event Received");
        log.info("Correlation Id : {}", event.correlationId());
        log.info("Flight Number  : {}", event.flightNumber());
        log.info("Departure Date : {}", event.departureDate());
        log.info("Processing completed successfully.");
        log.info("========================================");

    }

}
