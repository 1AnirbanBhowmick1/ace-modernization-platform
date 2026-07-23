package com.company.modernization.seatmap.dfdl.service;

import com.company.modernization.seatmap.dfdl.config.DaffodilConfiguration.DaffodilProperties;
import com.company.modernization.seatmap.dfdl.exception.SeatMapApiException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * HTTP client for the external seat-map API, with a local mock mode for docker demos.
 */
@Component
public class SeatMapApiClient {

    private static final Logger log = LoggerFactory.getLogger(SeatMapApiClient.class);
    private static final String MOCK_RESPONSE_FILE = "Respone_seatmapresponse_3.txt";

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String seatMapApiUrl;
    private final String samplesDir;
    private final boolean mockMode;

    public SeatMapApiClient(
            RestClient.Builder restClientBuilder,
            DaffodilProperties properties,
            ObjectMapper objectMapper) {
        this.seatMapApiUrl = properties.getSeatMapApiUrl();
        this.samplesDir = properties.getSamplesDir();
        this.objectMapper = objectMapper;
        this.restClient = restClientBuilder.build();
        this.mockMode = seatMapApiUrl == null
                || seatMapApiUrl.isBlank()
                || "mock".equalsIgnoreCase(seatMapApiUrl.trim());
        log.info("Seat-map API client configured for '{}' (mockMode={})", seatMapApiUrl, mockMode);
    }

    /**
     * POSTs seat-map request JSON and returns seat-map response JSON.
     * When {@code daffodil.seat-map-api-url=mock}, loads the sample response file.
     */
    public JsonNode callSeatMap(JsonNode seatMapRequest) {
        if (seatMapRequest == null || seatMapRequest.isNull() || seatMapRequest.isMissingNode()) {
            throw new SeatMapApiException("Seat-map request JSON is empty; cannot call " + seatMapApiUrl);
        }

        if (mockMode) {
            return loadMockResponse();
        }

        log.info("Calling seat-map API POST {}", seatMapApiUrl);
        long start = System.nanoTime();
        try {
            // Platform Sync API Call via rest client
            JsonNode response = restClient.post()
                    .uri(seatMapApiUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(seatMapRequest)
                    .retrieve()
                    .body(JsonNode.class);

            long elapsedMs = (System.nanoTime() - start) / 1_000_000L;
            if (response == null || response.isNull()) {
                throw new SeatMapApiException(
                        "Seat-map API returned an empty body from " + seatMapApiUrl + " (" + elapsedMs + " ms)");
            }
            log.info("Seat-map API call succeeded in {} ms", elapsedMs);
            return response;
        } catch (RestClientResponseException ex) {
            long elapsedMs = (System.nanoTime() - start) / 1_000_000L;
            String body = ex.getResponseBodyAsString();
            String detail = (body == null || body.isBlank()) ? ex.getStatusText() : truncate(body, 500);
            throw new SeatMapApiException(
                    "Seat-map API returned HTTP " + ex.getStatusCode().value()
                            + " from " + seatMapApiUrl + " after " + elapsedMs + " ms: " + detail,
                    ex.getStatusCode().value(),
                    ex);
        } catch (RestClientException ex) {
            long elapsedMs = (System.nanoTime() - start) / 1_000_000L;
            throw new SeatMapApiException(
                    "Seat-map API call failed to " + seatMapApiUrl + " after " + elapsedMs + " ms: "
                            + ex.getMessage(),
                    ex);
        }
    }

    private JsonNode loadMockResponse() {
        Path samples = Path.of(samplesDir).toAbsolutePath().normalize();
        Path responseFile = samples.resolve(MOCK_RESPONSE_FILE).normalize();
        if (!responseFile.startsWith(samples) || !Files.isRegularFile(responseFile)) {
            throw new SeatMapApiException(
                    "Mock seat-map response not found: " + responseFile
                            + ". Place " + MOCK_RESPONSE_FILE + " under samples or set SEATMAP_API_URL.");
        }
        try {
            log.info("Mock seat-map API: loading {}", responseFile);
            return objectMapper.readTree(Files.readString(responseFile));
        } catch (IOException ex) {
            throw new SeatMapApiException(
                    "Failed to read mock seat-map response from " + responseFile + ": " + ex.getMessage(), ex);
        }
    }

    private static String truncate(String value, int max) {
        if (value.length() <= max) {
            return value;
        }
        return value.substring(0, max) + "...";
    }
}
