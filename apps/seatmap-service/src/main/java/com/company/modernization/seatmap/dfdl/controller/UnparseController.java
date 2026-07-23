package com.company.modernization.seatmap.dfdl.controller;

import com.company.modernization.seatmap.dfdl.dto.EdifactBinaryResponse;
import com.company.modernization.seatmap.dfdl.service.SeatMapUnparseService;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dfdl")
public class UnparseController {

    private static final Logger log = LoggerFactory.getLogger(UnparseController.class);

    private final SeatMapUnparseService seatMapUnparseService;

    public UnparseController(SeatMapUnparseService seatMapUnparseService) {
        this.seatMapUnparseService = seatMapUnparseService;
    }

    /**
     * Reverse flow: seat-map response JSON → DFDL SMPRES unparse.
     *
     * <p>Request body: JSON matching {@code Respone_seatmapresponse_3.txt}.
     * Response JSON includes readable {@code edifact} text (IBM037 decoded) for checking,
     * plus {@code binaryBase64} for the exact EBCDIC {@code SMPRES.bin} bytes.
     */
    @PostMapping(
            value = "/unparse",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EdifactBinaryResponse> unparse(@RequestBody JsonNode seatMapResponse) {
        log.info("Request received: POST /unparse (output encoding=IBM037/EBCDIC)");
        byte[] binary = seatMapUnparseService.unparseSeatMapResponse(seatMapResponse);
        return ResponseEntity.ok(EdifactBinaryResponse.ok(binary));
    }
}
