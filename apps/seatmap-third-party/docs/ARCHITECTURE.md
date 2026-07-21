# Architecture Notes — IBM ACE Seat Map Integration POC

## 1. Purpose

These notes record the architecture actually implemented and verified for the Seat Map POC. They distinguish completed behavior from planned work and avoid representing the Java mock as a real airline platform.

## 2. System Context

### Participants

| Component | Responsibility | POC Status |
|---|---|---|
| Calling System | Sends SMPREQ EDIFACT | Represented by test invocation/sample |
| IBM ACE | Parses, transforms and orchestrates | Implemented for request journey |
| Existing Message Model Library | Defines SMPREQ/SMPRES structures | Reused |
| Java Spring Boot Mock | Simulates unavailable Seat Platform API | Implemented |
| Real Seat Platform | Actual downstream airline capability | Not connected |
| SMPRES Response Path | Converts JSON response to EDIFACT response | Next phase |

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
Response Transformation        [NEXT PHASE]
      |
      v
Existing SMPRES Model           [NEXT PHASE]
      |
      v
SMPRES EDIFACT                  [NEXT PHASE]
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

ACE receives an existing SMPREQ EDIFACT message. The design reuses the existing message-model library instead of introducing a new schema.

### Stage B — Parse

The SMPREQ message is represented in the ACE logical message tree through the existing DFDL model.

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

### ADR-005 — Do not add speculative request changes

**Decision:** Preserve the verified working request baseline.

**Reason:** Existing ESQL references environment state such as sender/channel information, but extra preservation logic should only be added when response-side analysis demonstrates a concrete dependency.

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

The POC was developed in an ACE Toolkit workspace. ACE command-line packaging/deployment commands were not available directly in the normal macOS shell, which indicates the ACE CLI environment must be initialized or executed from the appropriate ACE installation/runtime environment.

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
