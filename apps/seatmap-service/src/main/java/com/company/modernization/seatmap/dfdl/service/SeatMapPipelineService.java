package com.company.modernization.seatmap.dfdl.service;

import com.company.modernization.seatmap.dfdl.dto.ParseResponse;
import com.company.modernization.seatmap.dfdl.exception.DfdlParseException;
import com.company.modernization.seatmap.kafka.KafkaProducerService;
import com.company.modernization.seatmap.kafka.SeatMapEvent;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * End-to-end flow: SMPREQ binary -> parse -> Kafka event -> seat-map API -> unparse -> SMPRES binary.
 */
@Service
public class SeatMapPipelineService {

    private static final Logger log = LoggerFactory.getLogger(SeatMapPipelineService.class);

    private final DaffodilParserService parserService;
    private final SeatMapApiClient seatMapApiClient;
    private final SeatMapUnparseService unparseService;
    private final KafkaProducerService kafkaProducerService;

    public SeatMapPipelineService(
            DaffodilParserService parserService,
            SeatMapApiClient seatMapApiClient,
            SeatMapUnparseService unparseService,
            KafkaProducerService kafkaProducerService) {
        this.parserService = parserService;
        this.seatMapApiClient = seatMapApiClient;
        this.unparseService = unparseService;
        this.kafkaProducerService = kafkaProducerService;
    }

    /**
     * Parse request binary, publish Kafka event, call seat-map API with mapped request JSON,
     * then unparse the seat-map response JSON to an SMPRES binary.
     */
    public byte[] process(byte[] requestBinary) {
        log.info("Pipeline started: parse -> kafka -> seatmap -> unparse ({} bytes)", requestBinary.length);

        // Daffodil DFDL Parse request edifact to Java object
        ParseResponse parsed = parserService.parse(requestBinary);
        if (!parsed.isSuccess() || parsed.getJson() == null) {
            throw new DfdlParseException(
                    parsed.getError() != null ? parsed.getError() : "Parse produced no seat-map request JSON");
        }

        // parsed.getJson() is the Java object that represents the EDIFACT message.
        JsonNode seatMapRequest = parsed.getJson();
        publishKafkaEvent(seatMapRequest);
        log.info("Pipeline step 1/3: parse OK - calling seat-map API with request JSON");

        // Platform Sync API Call via rest client
        JsonNode seatMapResponse = seatMapApiClient.callSeatMap(seatMapRequest);
        log.info("Pipeline step 2/3: seat-map API OK - unparsing response JSON to binary");

        // Daffodil DFDL Unparse response Java object to SMPRES binary
        byte[] responseBinary = unparseService.unparseSeatMapResponse(seatMapResponse);
        log.info("Pipeline step 3/3: unparse OK - returning {} bytes", responseBinary.length);
        return responseBinary;
    }

    public byte[] processSampleFile(String fileName) {
        ParseResponse parsed = parserService.parseSampleFile(fileName);
        if (!parsed.isSuccess() || parsed.getJson() == null) {
            throw new DfdlParseException(
                    parsed.getError() != null ? parsed.getError() : "Parse produced no seat-map request JSON");
        }
        publishKafkaEvent(parsed.getJson());
        JsonNode seatMapResponse = seatMapApiClient.callSeatMap(parsed.getJson());
        return unparseService.unparseSeatMapResponse(seatMapResponse);
    }

    private void publishKafkaEvent(JsonNode seatMapRequest) {
        String correlationId = UUID.randomUUID().toString();
        String flightNumber = extractFlightNumber(seatMapRequest);
        String departureDate = extractDepartureDate(seatMapRequest);
        kafkaProducerService.publish(new SeatMapEvent(correlationId, flightNumber, departureDate));
        log.info("Published Kafka seatmap.requested event correlationId={} flight={}", correlationId, flightNumber);
    }

    private static String extractFlightNumber(JsonNode request) {
        JsonNode segments = request.path("FlightSegments");
        if (segments.isArray() && !segments.isEmpty()) {
            JsonNode flight = segments.get(0).path("FlightNumber");
            if (!flight.isMissingNode() && !flight.isNull()) {
                return flight.asText();
            }
        }
        return "UNKNOWN";
    }

    private static String extractDepartureDate(JsonNode request) {
        JsonNode segments = request.path("FlightSegments");
        if (segments.isArray() && !segments.isEmpty()) {
            String dateTime = segments.get(0).path("DepartureDateTime").asText(null);
            if (dateTime != null && dateTime.length() >= 10) {
                return dateTime.substring(0, 10);
            }
        }
        return "UNKNOWN";
    }
}
