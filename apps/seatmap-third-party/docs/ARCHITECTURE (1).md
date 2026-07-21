# Architecture Notes — IBM ACE Seat Map Integration POC

## 1. Purpose

These notes record the architecture actually implemented and verified for the Seat Map POC. They distinguish completed behavior from planned work and avoid representing the Java mock as a real airline platform.

## 2. System Context

### Participants

| Component | Responsibility | POC Status |
|---|---|---|
| Calling/Test System | Sends existing SMPREQ message | Represented by supplied `Request_SMPREQ_1.bin` and curl invocation |
| IBM ACE | Detects encoding, parses, transforms and orchestrates | Request journey implemented and E2E validated |
| Existing Message Model Library | Defines SMPREQ/SMPRES structures | Reused |
| Java Spring Boot Mock | Simulates unavailable Seat Platform API | Implemented |
| Real Seat Platform | Actual downstream airline capability | Not connected |
| SMPRES Response Path | Converts JSON response to EDIFACT response | Implemented and E2E validated |

## 3. Implemented Architecture

```text
+------------------+
| Calling/Test     |
| Client           |
+--------+---------+
         |
         | SMPREQ EDIFACT
         v
+------------------------------+
| IBM App Connect Enterprise   |
|                              |
|  1. Parse SMPREQ with DFDL   |
|  2. Create SeatMap JSON      |
|  3. Prepare HTTP request     |
|  4. Invoke downstream API    |
+---------------+--------------+
                |
                | HTTP POST /api/seatmap
                | application/json
                v
+------------------------------+
| Java Spring Boot Mock        |
| Dockerized                   |
|                              |
|  1. Receive request          |
|  2. Log request              |
|  3. Load realistic fixture   |
|  4. Return seat-map JSON     |
+---------------+--------------+
                |
                | HTTP 200 JSON
                v
+------------------------------+
| IBM ACE                     |
| Receives downstream JSON     |
+------------------------------+
```

## 4. Target End-to-End Architecture

```text
SMPREQ EDIFACT
      |
      v
IBM ACE Input
      |
      v
Existing SMPREQ DFDL Model
      |
      v
Request Transformation
      |
      v
Seat Platform JSON
      |
      v
HTTP Invocation
      |
      v
Java Mock Seat Platform
      |
      v
Realistic Seat Map JSON
      |
      v
Response Transformation        [COMPLETED]
      |
      v
Existing SMPRES Model           [COMPLETED]
      |
      v
SMPRES EDIFACT                  [COMPLETED]
```

## 5. Responsibility Boundaries

### IBM ACE owns

- receiving SMPREQ
- EDIFACT/DFDL parsing
- use of existing message models
- extracting business fields
- request transformation
- class-of-service normalization
- HTTP request preparation
- downstream invocation
- downstream response reception
- future JSON-to-SMPRES transformation
- future SMPRES serialization and return

### Java mock owns

- exposing a reachable downstream REST endpoint
- accepting the Seat Platform JSON contract
- logging the received request
- returning a supplied/realistic seat-map fixture
- enabling repeatable POC testing without the real API

### Java mock does not own

- EDIFACT parsing
- SMPREQ mapping
- SMPRES generation
- seat booking
- live inventory
- real airline business processing

## 6. Request Data Flow

### Stage A — SMPREQ ingestion

ACE receives the supplied binary sample:

```text
Request_SMPREQ_1.bin
```

through:

```text
POST /seatmap
Content-Type: application/octet-stream
```

The ACE input node uses the BLOB message domain. The design reuses the existing message-model library instead of introducing a new schema.

### Stage B — Detect encoding and parse

ACE inspects the incoming BLOB and detects the supported SMPREQ representation:

```text
ASCII marker:   X'534D50524551'
EBCDIC marker:  X'E2D4D7D9C5D8'
```

The POC selects:

```text
ASCII / UTF-8-compatible -> CCSID 1208
EBCDIC                   -> CCSID 500
```

The BLOB is then parsed with the existing `CYO_EDIFACT_XLater_MessageModel_Lib` DFDL model using root type `SMPREQ`. The parsed tree is retained under:

```text
Environment.Request.DFDL.SMPREQ
```

Unsupported input raises an error instead of silently producing an empty request.

### Stage C — Transform

ACE creates the downstream Seat Platform JSON. Verified output includes channel, currency, route, date, airline, flight, class-of-service and pricing fields.

### Stage D — Normalize business values

Existing ESQL behavior was inspected for class-of-service mapping. The `findClassOfService` function groups source booking classes into `J`, `O` and `Y` categories, preserving unknown values.

### Stage E — Invoke downstream

The POC flow prepares an HTTP request and calls:

```text
POST /api/seatmap
Content-Type: application/json
```

The observed POC endpoint configuration points to port 8080.

### Stage F — Receive response

The Java mock returns a large realistic seat-map JSON document. Observed structures include:

- rows and seats
- availability/occupancy/held state
- seat categories
- services and fees
- pricing tiers
- traveler pricing
- monuments and cabin layout elements
- errors array

## 7. Key Architecture Decisions

### ADR-001 — Reuse existing message models

**Decision:** Reuse `CYO_SMPREQ.xsd` and `CYO_SMPRES.xsd`.

**Reason:** The POC must demonstrate compatibility with the existing airline integration format rather than inventing a new one.

### ADR-002 — Reuse live transformation logic as reference

**Decision:** Inspect and align with supplied ESQL assets.

**Reason:** Request mapping fidelity is more valuable than a simplified invented mapping.

### ADR-003 — Mock only the unavailable downstream system

**Decision:** Implement a Dockerized Java Spring Boot mock.

**Reason:** The real Seat Platform is unavailable. Mocking it allows ACE orchestration and transformation to be demonstrated independently.

### ADR-004 — Return realistic supplied response data

**Decision:** Use a realistic JSON fixture rather than a tiny synthetic response.

**Reason:** The response phase needs representative rows, seats, availability, pricing, tiers and cabin monuments.

### ADR-005 — Preserve the parsed request baseline

**Decision:** Retain the parsed SMPREQ under `Environment.Request.DFDL.SMPREQ` and record relevant metadata including message type, sender ID and channel ID.

**Reason:** Existing response-side code references request/environment state. Additional state should only be added when a concrete response dependency is demonstrated.

### ADR-006 — Implement response mapping from existing code

**Decision:** Inspect existing response ESQL before writing JSON-to-SMPRES logic.

**Reason:** Prevents divergence from the live integration behavior.

## 8. Existing Assets of Architectural Interest

```text
CYO_EDIFACT_XLater_MessageModel_Lib/
  CYO_SMPREQ.xsd
  CYO_SMPRES.xsd

CYO_EDIFACT_Service_Appl/CYO/IV/
  CYO_Call_SeatMapAPI_SF.subflow
  CYO_Call_SeatMapAPI_SF_CreateRequest.esql
  CYO_Call_SeatMapAPI_SF_CreateResponse.esql
  CYO_Call_SeatMapAPI_SF_Process_SMPRES_Response.esql
  CYO_Common_SMPRES_Response.esql
  CYO_SeatMapRequest_StoreVariables.esql
  CYO_SeatMapRequest_SMPREQ_S.msgflow
  CYO_SMPREQ_Response.msgflow
```

## 9. Deployment Notes

### IBM ACE

The POC was developed in an ACE Toolkit workspace. The ACE CLI environment is initialized on macOS with:

```bash
source /Applications/IBM\ App\ Connect\ Enterprise.app/Contents/mqsi/server/bin/mqsiprofile
```

Verified runtime:

```text
MQSI 12.0.12.27
```

The application and shared library were successfully packaged with `mqsipackagebar` (`BIP1845I`) and deployed with `mqsideploy` (`BIP1092I`) to integration server `seatmap-server`.

For interactive testing:

```bash
IntegrationServer \
  --work-dir "$HOME/ace-work/seatmap-server" \
  --admin-rest-api 7600 \
  --http-port-number 7800 \
  --console-log
```

### Java

The Java service runs in Docker because a local Java/JVM installation is not required for the development workflow.

Observed runtime characteristics:

```text
Spring Boot: 3.5.3
Java runtime in container: 21
Container: seat-platform-service
Image: seat-platform-service:1.0
Port: 8080
```

## 10. Production Gaps

Before production use, the architecture would require decisions and implementation for:

- real Seat Platform connectivity
- endpoint externalization
- TLS and certificate handling
- authentication/authorization
- timeout/retry policy
- structured error mapping
- observability and correlation
- secrets management
- deployment topology
- scaling
- full SMPRES transformation
- contract regression testing

These are deliberately outside the current POC unless separately approved.


## 11. Verified End-to-End Evidence

The validated request path is:

```text
Request_SMPREQ_1.bin
 -> IBM ACE BLOB input
 -> ASCII / EBCDIC detection
 -> Dynamic CCSID selection
 -> Existing SMPREQ DFDL model
 -> Parsed SMPREQ logical tree
 -> Live-aligned ESQL transformation
 -> Seat Platform JSON
 -> HTTP invocation
 -> Dockerized Java Spring Boot mock
```

The Java mock received populated values:

```text
CurrencyCode:             USD
DepartureAirport:         LAX
ArrivalAirport:           DEN
DepartureDateTime:        2026-12-21
MarketingAirlineCode:     UA
OperatingAirlineCode:     UA
FlightNumber:             1275
OperatingFlightNumber:    1275
ClassOfService:           Y
ChannelId:                4101
ChannelName:              1A
```

This confirms that the request-side POC is not based on manually prepared JSON.

## 12. Current Implementation Status

### Completed and validated

- supplied SMPREQ binary used as test input
- ACE BLOB input
- ASCII SMPREQ detection
- EBCDIC SMPREQ detection logic
- dynamic CCSID selection
- existing SMPREQ DFDL model reuse
- parsed request under `Environment.Request.DFDL.SMPREQ`
- sender/channel metadata extraction
- request business mapping
- class-of-service normalization
- Seat Platform JSON creation
- HTTP request preparation
- Java mock invocation
- realistic response fixture
- BAR packaging and deployment
- real binary end-to-end request validation

### Next phase

- inspect the complete response-side dependency chain
- identify the minimum reusable response ESQL
- map Java JSON response to SMPRES logical structure
- reuse `CYO_SMPRES.xsd`
- serialize SMPRES through DFDL
- return final SMPRES
- compare generated output with supplied response samples

## 13. POC Boundary Statement

The current POC proves the request journey through the downstream mock and receipt of realistic JSON back in ACE. The Java Spring Boot service is a test double only; it is not a real Seat Platform, airline inventory service, or booking API.

The completed response milestone is:

```text
Java Seat Map JSON
 -> IBM ACE Response Transformation
 -> Existing SMPRES DFDL Model
 -> SMPRES EDIFACT / Binary Response
```

---

# Final End-to-End Completion Update

## Verified Final Status

The POC is now **complete and verified end to end for the agreed POC scope**.

The validated journey is:

```text
Request_SMPREQ_1.bin
 -> IBM ACE BLOB input
 -> ASCII/EBCDIC detection
 -> Dynamic CCSID selection
 -> Existing SMPREQ DFDL model
 -> Environment.Request.DFDL.SMPREQ
 -> SMPREQ-to-Seat-Platform JSON transformation
 -> HTTP invocation
 -> Dockerized Java Spring Boot mock
 -> Realistic seat-map JSON
 -> IBM ACE response transformation
 -> SMPRES logical tree
 -> Existing SMPRES DFDL model
 -> IBM-500/EBCDIC serialization
 -> HTTP 200 application/octet-stream
 -> Binary SMPRES response
```

## Response Transformation Completed

ACE now receives the downstream JSON response and creates the SMPRES response in:

```text
SeatMap_POC/CreateSeatMapSmpresResponse.esql
```

The response path uses the preserved request context and the existing message-model library:

```text
CYO_EDIFACT_XLater_MessageModel_Lib
```

with root type:

```text
SMPRES
```

## Schema-Correct UNB Mapping

Initial DFDL serialization exposed that `UNB.S002` and `UNB.S003` cannot be copied wholesale because they use different schema types.

Verified schema definitions:

```text
TYPE_S002
 -> EL0004_SenderId

TYPE_S003
 -> EL0010_RecipientId
```

The response now reverses sender and recipient field by field:

```text
Response S002.EL0004_SenderId
    <- Request S003.EL0010_RecipientId

Response S003.EL0010_RecipientId
    <- Request S002.EL0004_SenderId
```

This removed the DFDL `CTDU4004E` serialization failure for `EL0010_RecipientId`.

## Schema-Correct UNH/S009 Mapping

A second DFDL serialization issue showed that the response tree used the wrong message-type element name.

The schema-defined field is:

```text
EL0065_MessageType
```

not:

```text
EL0065_MsgType
```

`UNH.S009` is now built field by field in schema order:

```text
EL0065_MessageType
EL0052_MsgTypeVersionNum
EL0054_MsgTypeReleaseNum
EL0051_ControlAgency
```

The response message type is explicitly set to:

```text
SMPRES
```

This removed the DFDL `CTDU4004E` failure for the S009 message-type element.

## SMPRES Serialization Completed

ACE serializes:

```text
Environment.ResponseDFDL.SMPRES
```

using:

```text
Encoding: 546
CCSID:    500
Library:  CYO_EDIFACT_XLater_MessageModel_Lib
Type:     SMPRES
Options:  FolderBitStream
```

The result is an IBM-500/EBCDIC binary EDIFACT response.

## HTTP Binary Response Completed

The outgoing ACE message is rebuilt as:

```text
Properties
HTTPReplyHeader
BLOB
```

with:

```text
Content-Type: application/octet-stream
```

This ensures the serialized SMPRES is returned as binary EDIFACT rather than being described as XML.

## Final Verified HTTP Evidence

Observed:

```text
HTTP/1.1 200 OK
Content-Type: application/octet-stream
Content-Length: 144
```

The response file was verified as:

```text
144 bytes
```

## Final Verified SMPRES

The 144-byte response decoded from IBM-500 as:

```text
UNB+IATB:1+UA1SM+1APPC+260622:0136+01735HSGF30001'
UNH+1+SMPRES:93:2:IA+0001CT1XTH0F4B'
TVL+211226+LAX+DEN+UA+1275:L'
UNT+3+1'
UNZ+1+01735HSGF30001'
```

## Final Completion Assessment

### Request-side POC

**Status: Complete and verified.**

```text
SMPREQ EDIFACT
 -> Existing DFDL parsing
 -> ACE request transformation
 -> HTTP invocation
 -> Java mock
 -> Realistic JSON response
```

### Response-side POC

**Status: Complete and verified for the current POC scope.**

```text
Realistic seat-map JSON
 -> ACE response transformation
 -> SMPRES logical tree
 -> Existing SMPRES DFDL model
 -> IBM-500/EBCDIC serialization
 -> HTTP 200 binary response
```

### Full SMPREQ-to-SMPRES Journey

**Status: Complete and verified for the current POC scope.**

## Remaining Work Outside Current POC Scope

The following are production-hardening or expansion items and are not blockers for the completed POC:

- real Seat Platform connectivity
- endpoint externalization
- TLS and certificate handling
- authentication and authorization
- timeout and retry policy
- structured error mapping
- observability and correlation
- secrets management
- production deployment topology
- scaling
- broader SMPRES business-field coverage
- contract regression testing
- negative-path and malformed-message testing

## Reproducible Final Test

```bash
rm -f "$HOME/ace-work/deploy/SeatMap_POC.bar"

mqsipackagebar \
  -a "$HOME/ace-work/deploy/SeatMap_POC.bar" \
  -w "$HOME/IBM/ACET12/workspace" \
  -k SeatMap_POC \
  -y CYO_EDIFACT_XLater_MessageModel_Lib

mqsideploy \
  --admin-host localhost \
  --admin-port 7600 \
  --integration-server seatmap-server \
  --bar-file "$HOME/ace-work/deploy/SeatMap_POC.bar"

rm -f "$HOME/Desktop/actual-smpres.bin"

curl -v \
  -H "Content-Type: application/octet-stream" \
  --data-binary @"$HOME/Downloads/Request_SMPREQ_1.bin" \
  http://127.0.0.1:7800/seatmap \
  --output "$HOME/Desktop/actual-smpres.bin"
```

Decode:

```bash
python3 - <<'PY'
from pathlib import Path

p = Path.home() / "Desktop/actual-smpres.bin"
data = p.read_bytes()

print("Bytes:", len(data))
print()
print(data.decode("cp500"))
PY
```

Expected verified output:

```text
Bytes: 144

UNB+IATB:1+UA1SM+1APPC+260622:0136+01735HSGF30001'UNH+1+SMPRES:93:2:IA+0001CT1XTH0F4B'TVL+211226+LAX+DEN+UA+1275:L'UNT+3+1'UNZ+1+01735HSGF30001'
```

