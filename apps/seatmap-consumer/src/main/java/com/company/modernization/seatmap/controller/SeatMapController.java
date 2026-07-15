package com.company.modernization.seatmap.controller;

import com.company.modernization.seatmap.dto.SeatMapRequest;
import com.company.modernization.seatmap.dto.SeatMapResponse;
import com.company.modernization.seatmap.service.SeatMapService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/seatmap")
public class SeatMapController {

    private final SeatMapService service;

    public SeatMapController(SeatMapService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<SeatMapResponse> process(
            @Valid @RequestBody SeatMapRequest request) {

        return ResponseEntity.ok(service.process(request));
    }
}
