# IBM ACE Seat Map POC --- End-to-End Testing Guide

## Purpose

This document describes how to run and validate the current IBM App
Connect Enterprise (ACE) Seat Map POC end to end.

The tested request flow is:

`Real SMPREQ binary → IBM ACE BLOB input → ASCII/EBCDIC detection → DFDL parsing with existing CYO message model → SMPREQ-to-JSON transformation → Java Spring Boot mock Seat Platform API → response returned to ACE → response returned to test client`

The current request-side transformation has been validated with the
supplied `Request_SMPREQ_1.bin` sample.

## Prerequisites

-   IBM ACE 12 is installed.
-   ACE work directory exists at `$HOME/ace-work/seatmap-server`.
-   The `SeatMap_POC` BAR has already been deployed.
-   Java Spring Boot mock container is running as
    `seat-platform-service`.
-   Sample exists at `$HOME/Downloads/Request_SMPREQ_1.bin`.
-   ACE HTTP port is `7800`.
-   ACE Admin REST API port is `7600`.
-   Java mock API is available on port `8080`.

## Terminal Setup

Use **3 terminals**.

### Terminal 1 --- IBM ACE interactive runtime

Load ACE environment:

``` bash
source /Applications/IBM\ App\ Connect\ Enterprise.app/Contents/mqsi/server/bin/mqsiprofile
```

Start ACE interactively:

``` bash
IntegrationServer \
  --work-dir "$HOME/ace-work/seatmap-server" \
  --admin-rest-api 7600 \
  --http-port-number 7800 \
  --console-log
```

Keep this terminal open. Use it to observe startup, message-flow
initialization, DFDL/ESQL errors, and downstream HTTP failures.

> Important: ACE 12 uses `--http-port-number`, not `--http-port`.

If port `7600` or `7800` is already in use, an ACE server may already be
running. Do not start a second instance on the same ports.

### Terminal 2 --- Java mock interactive logs

``` bash
cd "$HOME/Desktop/projects/seat-platform-service"
```

Confirm the container:

``` bash
docker ps --filter name=seat-platform-service
```

Follow logs:

``` bash
docker logs -f seat-platform-service
```

Keep this terminal open. A successful ACE call should show
`RECEIVED SEAT MAP REQUEST FROM IBM ACE` followed by transformed JSON.

### Terminal 3 --- End-to-end test client

Confirm the real binary sample:

``` bash
ls -lh "$HOME/Downloads/Request_SMPREQ_1.bin"
```

Send it to ACE:

``` bash
curl -v \
  -X POST \
  -H "Content-Type: application/octet-stream" \
  --data-binary @"$HOME/Downloads/Request_SMPREQ_1.bin" \
  "http://localhost:7800/seatmap" \
  -o "$HOME/Downloads/ace-seatmap-response.out"
```

## Expected Request-Side Result

The Java mock should receive populated values including:

-   Currency: `USD`
-   Departure: `LAX`
-   Arrival: `DEN`
-   Departure date: `2026-12-21`
-   Marketing airline: `UA`
-   Operating airline: `UA`
-   Flight number: `1275`
-   Operating flight number: `1275`
-   Class of service: `Y`
-   Channel ID: `4101`
-   Channel name: `1A`

Expected JSON shape:

``` json
{
  "ChannelId": "4101",
  "ChannelName": "1A",
  "CurrencyCode": "USD",
  "RecordLocator": "",
  "ProductCode": "",
  "FlightSegments": [
    {
      "DepartureAirport": {"IataCode": "LAX"},
      "ArrivalAirport": {"IataCode": "DEN"},
      "DepartureDateTime": "2026-12-21",
      "MarketingAirlineCode": "UA",
      "OperatingAirlineCode": "UA",
      "FlightNumber": 1275,
      "OperatingFlightNumber": 1275,
      "ClassOfService": "Y",
      "Pricing": "true"
    }
  ]
}
```

## Inspect the Final Response

``` bash
ls -lh "$HOME/Downloads/ace-seatmap-response.out"
file "$HOME/Downloads/ace-seatmap-response.out"
```

Inspect the beginning:

``` bash
head -c 500 "$HOME/Downloads/ace-seatmap-response.out"
echo
```

For binary/encoded output:

``` bash
xxd -l 256 "$HOME/Downloads/ace-seatmap-response.out"
```

## End-to-End Runtime Sequence

``` text
Terminal 3: Request_SMPREQ_1.bin
        ↓ HTTP POST /seatmap
Terminal 1: IBM ACE BLOB input
        ↓
ASCII / EBCDIC detection
        ↓
Existing CYO_SMPREQ DFDL model parsing
        ↓
SMPREQ business-field extraction
        ↓
Live-aligned transformation logic
        ↓
Seat Platform JSON
        ↓
Java Spring Boot mock API
        ↓
Terminal 2: transformed JSON visible in logs
        ↓
Java returns realistic seat-map JSON
        ↓
Terminal 1: ACE receives downstream response
        ↓
Terminal 3: ace-seatmap-response.out
```

## Troubleshooting

### ACE commands not found

``` bash
source /Applications/IBM\ App\ Connect\ Enterprise.app/Contents/mqsi/server/bin/mqsiprofile
which mqsipackagebar
which mqsideploy
```

### `Unrecognized argument: --http-port`

Use:

``` text
--http-port-number 7800
```

### Port 7600 or 7800 already in use

An ACE server may already be running. Do not start another instance on
the same ports.

### Java logs show no request

Check that ACE is running, the flow is deployed, curl targets
`http://localhost:7800/seatmap`, the Java container is running, and ACE
can reach the downstream mock.

### Java receives null business fields

Check SMPREQ parsing and ESQL extraction. The validated implementation
parses into:

``` text
Environment.Request.DFDL.SMPREQ
```

## Current Validated POC Status

The request side is validated end to end:

-   Real supplied `Request_SMPREQ_1.bin` is used.
-   ACE receives the request as BLOB.
-   ACE detects ASCII/UTF-8 versus EBCDIC.
-   ACE parses SMPREQ using the existing
    `CYO_EDIFACT_XLater_MessageModel_Lib`.
-   ACE extracts values from the parsed DFDL tree.
-   ACE applies live CYO/IV-aligned class-of-service mapping.
-   ACE creates the Seat Platform JSON request.
-   ACE calls the Dockerized Java Spring Boot mock.
-   Java receives the expected populated request values.

This is the validated request-side baseline before implementing the full
`Java JSON response → ACE → SMPRES DFDL → final EDIFACT/binary response`
transformation.
