# IBM ACE Seat Map Integration POC

## Overview

This proof of concept demonstrates how IBM App Connect Enterprise (ACE) receives an existing airline **SMPREQ binary** message, detects its supported encoding, parses it using the supplied DFDL message model, transforms it into the JSON contract expected by a Seat Platform API, invokes a downstream service, and receives a realistic seat-map JSON response.

The downstream Seat Platform is not available for this POC. A Dockerized Java Spring Boot service is therefore used as a mock downstream API.

The POC intentionally reuses supplied/live integration assets where practical instead of inventing a new business format or redesigning the existing integration.

## POC Objective

Demonstrate this target journey:

```text
Calling System
    |
    | SMPREQ EDIFACT
    v
IBM ACE
    |
    | Parse with existing SMPREQ message model
    | Transform EDIFACT -> Seat Platform JSON
    v
Seat Platform API
    |
    | POC: Dockerized Java Spring Boot mock
    | Returns realistic seat-map JSON
    v
IBM ACE
    |
    | Planned next phase: JSON -> SMPRES
    v
Calling System
```

## Current Status

### Completed and verified

- Supplied `Request_SMPREQ_1.bin` is used as the end-to-end test input.
- ACE receives the request in the BLOB message domain.
- ACE detects ASCII/UTF-8-compatible and EBCDIC SMPREQ representations.
- ACE selects CCSID `1208` or `500` as appropriate.
- Existing SMPREQ EDIFACT input is accepted by ACE.
- Existing ACE/DFDL message-model assets are used to parse the SMPREQ structure.
- ACE transforms the parsed request into Seat Platform JSON.
- Request mapping has been aligned with supplied/live ESQL logic where inspected.
- ACE invokes the downstream HTTP endpoint.
- Dockerized Java Spring Boot mock service receives the ACE-generated JSON.
- The mock returns a realistic, supplied seat-map JSON payload.
- End-to-end request journey has been demonstrated.
- The returned JSON includes realistic seat rows, seat states, tiers, pricing, monuments and error structures.

### Not yet complete

- Full JSON response to SMPRES transformation.
- Final SMPRES EDIFACT serialization.
- End-to-end comparison of generated SMPRES against the supplied SMPRES sample.
- Production-grade error handling, security, observability and deployment hardening.

## Verified Request Payload

The Java service logged the request received from IBM ACE:

```json
{
  "ChannelId": "4101",
  "ChannelName": "1A",
  "CurrencyCode": "USD",
  "RecordLocator": "",
  "ProductCode": "",
  "FlightSegments": [
    {
      "DepartureAirport": {
        "IataCode": "LAX"
      },
      "ArrivalAirport": {
        "IataCode": "DEN"
      },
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

## Key ACE Assets Used or Inspected

### Message model library

```text
CYO_EDIFACT_XLater_MessageModel_Lib/
├── CYO_SMPREQ.xsd
└── CYO_SMPRES.xsd
```

### Existing/live request and response assets

```text
CYO_EDIFACT_Service_Appl/CYO/
├── CYO_Call_SeatMapAPI_SF_CreateRequest.esql
├── CYO_Call_SeatMapAPI_SF_CreateResponse.esql
├── CYO_Call_SeatMapAPI_SF_Process_SMPRES_Response.esql
├── CYO_Common_SMPRES_Response.esql
├── CYO_SeatMapRequest_CreateFinalResponse.esql
├── CYO_SeatMapRequest_StoreVariables.esql
└── IV/
    ├── CYO_Call_SeatMapAPI_SF.subflow
    ├── CYO_Call_SeatMapAPI_SF_CreateRequest.esql
    ├── CYO_Call_SeatMapAPI_SF_CreateResponse.esql
    ├── CYO_Call_SeatMapAPI_SF_Process_SMPRES_Response.esql
    ├── CYO_Common_SMPRES_Response.esql
    ├── CYO_SMPREQ_Response.msgflow
    ├── CYO_SeatMapRequest_SMPREQ_S.msgflow
    └── CYO_SeatMapRequest_StoreVariables.esql
```

## POC ACE Flow

The POC message flow contains the following logical sequence:

```text
Input
  -> CreateSeatMapJsonRequest
  -> Prepare HTTP Request
  -> HTTP/WS Request
  -> Reply/Response path
```

The inspected `.msgflow` showed:

- input node configured with BLOB message domain

- Compute node using `CreateSeatMapJsonRequest.Main`
- Compute node named `Prepare HTTP Request`
- Request node targeting `http://localhost:8080/api/seatmap`
- Connections in the order request transformation -> HTTP preparation -> downstream request

> Note: endpoint configuration is POC-specific and should be externalized for a production implementation.

## Live-Code Alignment Already Investigated

### Class of service extraction

Existing ESQL logic obtains class of service from the applicable input structure and falls back to an empty string.

For SMPREQ, the inspected logic references:

```text
InputRoot.DFDL.SMPREQ.TVL.C308.EL7037_CharacteristicId
```

### Class normalization

Existing `findClassOfService` logic normalizes booking classes into cabin groups:

- Business-related values -> `J`
- Premium-related values -> `O`
- Economy-related values -> `Y`
- Unknown values -> unchanged

The verified POC request produced:

```json
"ClassOfService": "Y"
```

### Sender and channel handling

Existing ESQL was inspected and contains:

```text
saveSenderID:
Environment.Request.DFDL.[1].UNB.S002.EL0004_SenderId

saveChannelID:
Environment.Request.DFDL.[1].ORG."C336a_13.1".EL9906_CompanyId
```

These findings are documented for fidelity with the existing flow. The working request path should not be modified speculatively unless response-side dependencies prove that additional environment preservation is required.

## Java Mock Service

### Responsibility

The Java service does not perform EDIFACT parsing or ACE transformations. It represents the unavailable Seat Platform downstream dependency.

### Technology

- Java 21 runtime in container
- Spring Boot 3.5.3
- REST endpoint: `POST /api/seatmap`
- Consumes: `application/json`
- Produces: `application/json`
- Docker image observed: `seat-platform-service:1.0`
- Host port observed: `8080`

### Behavior

1. Receives JSON generated by IBM ACE.
2. Deserializes the request into `SeatMapRequest`.
3. Logs the received request for verification.
4. Loads a realistic JSON response from classpath resources.
5. Returns HTTP 200 with the seat-map JSON.

The service is deliberately a mock. It does not book seats, call a real airline platform, or dynamically calculate live inventory.

## How to Verify

### Check the Java container

```bash
docker ps
```

### Inspect container configuration

```bash
docker inspect seat-platform-service \
  --format 'Image={{.Config.Image}} Ports={{json .HostConfig.PortBindings}}'
```

### Inspect received ACE request

```bash
docker logs --since 2m seat-platform-service
```

Expected evidence includes:

```text
RECEIVED SEAT MAP REQUEST FROM IBM ACE
```

followed by the transformed JSON request.

### Validate response characteristics

The realistic response should contain structures such as:

- seat rows and seat numbers
- `isAvailable`
- `isOccupied`
- `isHeld`
- `seatType`
- `sellableSeatCategory`
- `servicesAndFees`
- `tiers`
- `pricing`
- `monumentRows`
- `AISLE`
- `LAV`
- `GALLEY`
- `errors`

## Scope Boundary

This POC proves integration and transformation behavior. It does not claim:

- connection to the real United Seat Platform
- live seat availability
- live seat booking
- production authentication
- production resilience
- production observability
- complete SMPRES response generation yet

## Next Phase

The next phase is response transformation:

```text
Seat Platform JSON
    ->
Inspect existing live response ESQL
    ->
Map JSON response to SMPRES logical structure
    ->
Serialize with existing SMPRES message model
    ->
Return SMPRES EDIFACT
    ->
Compare with supplied sample response
```

Implementation should begin from the existing response assets rather than creating a new mapping from scratch.


## Request Parsing Details

### Encoding detection

```text
ASCII SMPREQ marker:   X'534D50524551'
EBCDIC SMPREQ marker:  X'E2D4D7D9C5D8'
```

Selected CCSIDs:

```text
ASCII / UTF-8-compatible -> 1208
EBCDIC                   -> 500
```

### DFDL parsing

The incoming BLOB is parsed with:

```text
Library: CYO_EDIFACT_XLater_MessageModel_Lib
Type:    SMPREQ
```

The parsed tree is retained under:

```text
Environment.Request.DFDL.SMPREQ
```

## Packaging and Deployment

Initialize the ACE CLI:

```bash
source /Applications/IBM\ App\ Connect\ Enterprise.app/Contents/mqsi/server/bin/mqsiprofile
```

Verified runtime:

```text
MQSI 12.0.12.27
```

Package:

```bash
mkdir -p "$HOME/ace-work/deploy"
rm -f "$HOME/ace-work/deploy/SeatMap_POC.bar"

mqsipackagebar \
  -a "$HOME/ace-work/deploy/SeatMap_POC.bar" \
  -w "$HOME/IBM/ACET12/workspace" \
  -k SeatMap_POC \
  -y CYO_EDIFACT_XLater_MessageModel_Lib
```

Expected success:

```text
BIP1845I: Command completed successfully.
```

Deploy:

```bash
mqsideploy \
  --admin-host localhost \
  --admin-port 7600 \
  --integration-server seatmap-server \
  --bar-file "$HOME/ace-work/deploy/SeatMap_POC.bar"
```

Expected success:

```text
BIP1092I: The deployment request was processed successfully.
```

## End-to-End Testing

Use three terminals.

### Terminal 1 — Java mock logs

```bash
docker logs -f seat-platform-service
```

### Terminal 2 — IBM ACE integration server

```bash
source /Applications/IBM\ App\ Connect\ Enterprise.app/Contents/mqsi/server/bin/mqsiprofile

IntegrationServer \
  --work-dir "$HOME/ace-work/seatmap-server" \
  --admin-rest-api 7600 \
  --http-port-number 7800 \
  --console-log
```

Keep this terminal running.

### Terminal 3 — Send the supplied SMPREQ binary

```bash
curl -v \
  -X POST \
  -H "Content-Type: application/octet-stream" \
  --data-binary "@$HOME/Downloads/Request_SMPREQ_1.bin" \
  "http://localhost:7800/seatmap"
```

In Terminal 1, expect:

```text
RECEIVED SEAT MAP REQUEST FROM IBM ACE
```

followed by populated values including `USD`, `LAX`, `DEN`, `2026-12-21`, `UA`, `1275` and `Y`.

## Supporting Documentation

- `ARCHITECTURE.md` — architecture, boundaries, ADRs and verified runtime design
- `WORK_COMPLETED.md` — completed work, evidence and remaining work
