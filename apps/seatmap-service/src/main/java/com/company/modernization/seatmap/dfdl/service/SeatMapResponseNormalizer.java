package com.company.modernization.seatmap.dfdl.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Normalizes external seat-map API responses into the ACE-style JSON shape
 * expected by {@link SeatMapResponseMapper}.
 *
 * <p>Supports both:
 * <ul>
 *   <li>Full ACE inventory JSON ({@code flightInfo}/{@code cabins}/...)</li>
 *   <li>Simple mock JSON with {@code FlightSegments}/{@code Seats}</li>
 * </ul>
 */
@Component
public class SeatMapResponseNormalizer {

    private static final Logger log = LoggerFactory.getLogger(SeatMapResponseNormalizer.class);
    private static final Pattern SEAT_NUMBER = Pattern.compile("^(\\d+)([A-Za-z])$");

    private final ObjectMapper objectMapper;

    public SeatMapResponseNormalizer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public JsonNode normalize(JsonNode response) {
        if (response == null || response.isNull() || response.isMissingNode()) {
            return response;
        }
        if (response.has("flightInfo") || response.has("cabins")) {
            return response;
        }
        if (response.has("FlightSegments")) {
            log.info("Normalizing simple FlightSegments seat-map response for SMPRES unparse");
            return fromSimpleFlightSegments(response);
        }
        return response;
    }

    private JsonNode fromSimpleFlightSegments(JsonNode response) {
        ObjectNode out = objectMapper.createObjectNode();

        ObjectNode tx = out.putObject("transactionIdentifiers");
        tx.put("transactionId", UUID.randomUUID().toString());
        tx.put("channelName", "1A");
        tx.put("recordLocator", text(response, "RecordLocator", ""));

        JsonNode segments = response.path("FlightSegments");
        JsonNode first = (segments.isArray() && !segments.isEmpty()) ? segments.get(0) : objectMapper.createObjectNode();

        String flightNumberRaw = text(first, "FlightNumber", "0");
        String carrier = "UA";
        String flightDigits = flightNumberRaw;
        if (flightNumberRaw.length() >= 3 && Character.isLetter(flightNumberRaw.charAt(0))) {
            carrier = flightNumberRaw.substring(0, 2).toUpperCase(Locale.ROOT);
            flightDigits = flightNumberRaw.substring(2);
        }

        ObjectNode flight = out.putObject("flightInfo");
        flight.put("marketingCarrierCode", carrier);
        flight.put("operatingCarrierCode", carrier);
        try {
            flight.put("marketingFlightNumber", Integer.parseInt(flightDigits.replaceAll("\\D", "")));
            flight.put("operatingFlightNumber", Integer.parseInt(flightDigits.replaceAll("\\D", "")));
        } catch (NumberFormatException ex) {
            flight.put("marketingFlightNumber", 0);
            flight.put("operatingFlightNumber", 0);
        }
        flight.put("departureAirport", text(first, "Origin", ""));
        flight.put("arrivalAirport", text(first, "Destination", ""));
        flight.put("departureDate", text(first, "DepartureDate", "2026-12-21"));

        ObjectNode aircraft = out.putObject("aircraftInfo");
        aircraft.put("icr", "B3S");

        String cabinCode = text(first, "Cabin", "Y");
        tx.put("cabinCode", cabinCode);

        ArrayNode cabins = out.putArray("cabins");
        cabins.add(buildCabin(first, cabinCode));
        return out;
    }

    private ObjectNode buildCabin(JsonNode segment, String cabinCode) {
        ObjectNode cabin = objectMapper.createObjectNode();
        cabin.put("cabinType", cabinCode);

        JsonNode seats = segment.path("Seats");
        TreeMap<Integer, Map<String, ObjectNode>> byRow = new TreeMap<>();
        Set<String> columns = new LinkedHashSet<>();

        if (seats.isArray()) {
            for (JsonNode seat : seats) {
                String seatNumber = text(seat, "SeatNumber", "");
                Matcher m = SEAT_NUMBER.matcher(seatNumber.trim());
                if (!m.matches()) {
                    continue;
                }
                int rowNumber = Integer.parseInt(m.group(1));
                String letter = m.group(2).toUpperCase(Locale.ROOT);
                columns.add(letter);

                ObjectNode mapped = objectMapper.createObjectNode();
                mapped.put("number", seatNumber);
                mapped.put("letter", letter);
                mapped.put("rowNumber", rowNumber);
                boolean available = isAvailable(seat);
                mapped.put("isAvailable", available);
                mapped.put("isOccupied", !available);
                mapped.put("isHeld", false);
                mapped.put("isRemovedSeat", false);
                mapped.put("location", guessLocation(letter));

                byRow.computeIfAbsent(rowNumber, ignored -> new LinkedHashMap<>()).put(letter, mapped);
            }
        }

        if (columns.isEmpty()) {
            columns.add("A");
            columns.add("B");
            columns.add("C");
            columns.add("D");
            columns.add("E");
            columns.add("F");
        }

        cabin.put("layout", String.join("", columns));
        ArrayNode rows = cabin.putArray("rows");
        if (byRow.isEmpty()) {
            ObjectNode row = rows.addObject();
            row.put("number", 12);
            row.putArray("seats");
        } else {
            for (Map.Entry<Integer, Map<String, ObjectNode>> entry : byRow.entrySet()) {
                ObjectNode row = rows.addObject();
                row.put("number", entry.getKey());
                ArrayNode seatArr = row.putArray("seats");
                for (ObjectNode seatNode : entry.getValue().values()) {
                    seatArr.add(seatNode);
                }
            }
        }
        return cabin;
    }

    private static boolean isAvailable(JsonNode seat) {
        String availability = text(seat, "Availability", "AVAILABLE").toUpperCase(Locale.ROOT);
        return availability.contains("AVAIL") || "F".equals(availability) || "FREE".equals(availability);
    }

    private static String guessLocation(String letter) {
        return switch (letter) {
            case "A", "F" -> "Window";
            case "C", "D" -> "Aisle";
            default -> "Middle";
        };
    }

    private static String text(JsonNode node, String field, String fallback) {
        JsonNode value = node.path(field);
        if (value.isMissingNode() || value.isNull()) {
            return fallback;
        }
        String text = value.asText();
        return text == null || text.isBlank() ? fallback : text;
    }
}
