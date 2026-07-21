package com.united.seatplatform.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.united.seatplatform.model.SeatMapRequest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.InputStream;

@RestController
@RequestMapping("/api/seatmap")
public class SeatMapController {

    private final ObjectMapper objectMapper;

    public SeatMapController(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<JsonNode> getSeatMap(
            @RequestBody SeatMapRequest request
    ) throws IOException {

        String receivedJson =
                objectMapper
                        .writerWithDefaultPrettyPrinter()
                        .writeValueAsString(request);

        System.out.println("========================================");
        System.out.println("RECEIVED SEAT MAP REQUEST FROM IBM ACE");
        System.out.println("========================================");
        System.out.println(receivedJson);
        System.out.println("========================================");

        ClassPathResource resource =
                new ClassPathResource("mock/seatmap-response.json");

        try (InputStream inputStream = resource.getInputStream()) {
            JsonNode response =
                    objectMapper.readTree(inputStream);

            return ResponseEntity.ok(response);
        }
    }
}