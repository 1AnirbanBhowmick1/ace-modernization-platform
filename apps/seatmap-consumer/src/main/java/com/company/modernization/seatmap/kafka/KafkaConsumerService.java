package com.company.modernization.seatmap.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    @KafkaListener(
            topics = "seatmap.requested",
            groupId = "seatmap-service"
    )
    public void consume(SeatMapEvent event) {

        System.out.println("========================================");
        System.out.println("SeatMap Event Received");
        System.out.println(event);
        System.out.println("========================================");

    }

}
