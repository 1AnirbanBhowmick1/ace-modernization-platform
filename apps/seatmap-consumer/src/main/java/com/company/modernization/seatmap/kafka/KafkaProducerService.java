package com.company.modernization.seatmap.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {

    private static final String TOPIC = "seatmap.requested";

    private final KafkaTemplate<String, SeatMapEvent> kafkaTemplate;

    public KafkaProducerService(KafkaTemplate<String, SeatMapEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(SeatMapEvent event) {

        kafkaTemplate.send(
                TOPIC,
                event.correlationId(),
                event
        );

    }

}
