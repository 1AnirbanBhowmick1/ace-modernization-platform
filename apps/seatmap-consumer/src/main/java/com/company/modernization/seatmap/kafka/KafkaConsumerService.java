package com.company.modernization.seatmap.kafka;

import com.company.modernization.seatmap.persistence.SeatMapRequestEntity;
import com.company.modernization.seatmap.persistence.SeatMapRequestRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    private static final Logger log =
            LoggerFactory.getLogger(KafkaConsumerService.class);

    private final SeatMapRequestRepository repository;

    public KafkaConsumerService(SeatMapRequestRepository repository) {
        this.repository = repository;
    }

    @KafkaListener(
            topics = "seatmap.requested",
            groupId = "seatmap-service"
    )
    public void consume(SeatMapEvent event) {

        SeatMapRequestEntity entity = new SeatMapRequestEntity(
                event.correlationId(),
                event.flightNumber(),
                event.departureDate(),
                "PROCESSED"
        );

        repository.save(entity);

        log.info("========================================");
        log.info("SeatMap Event Saved");
        log.info("Correlation Id : {}", event.correlationId());
        log.info("========================================");
    }
}
