package com.company.modernization.seatmap.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {

    private static final Logger log =
            LoggerFactory.getLogger(KafkaProducerService.class);

    public void publish(SeatMapEvent event) {

        log.info("Publishing event to Kafka: {}", event);

        // Actual KafkaTemplate implementation
        // will be added later.

    }

}