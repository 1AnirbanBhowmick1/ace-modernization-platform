# DFDL / EDIFACT Review Checklist — seatmap-service

**Purpose:** Confirm development follows the senior’s EDIFACT-in-DFDL guidance, while preserving IBM ACE seatmap (SMPREQ/SMPRES) wire compatibility.

**Runtime:** Apache Daffodil `3.10.0`  
**Schemas:** `schemas/CYO_SMPREQ.xsd` (parse), `schemas/CYO_SMPRES.xsd` (unparse)  
**Base URL:** `http://localhost:8080`

---

## 1. Schema alignment (vs senior DFDL EDIFACT guidance)

| # | Senior guidance | Evidence in this project | Status |
|---|-----------------|--------------------------|--------|
| 1 | Global DFDL format + escape scheme | `schemas/RecordSeparatedFieldFormat.xsd` → `RecordEscapeScheme` | Done |
| 2 | Composite elements separated by `:` | e.g. `schemas/CDE_UNB_13_1.xsd` → `dfdl:separator=": %#31; or %#x1f;"` | Done |
| 3 | Segments separated by `+`, terminated by `'` | e.g. `CDE_UNB_13_1.xsd` → `separator="+ ..."`, `terminator="' ..."` | Done |
| 4 | Interchange hierarchy UNB → UNH → body → UNT → UNZ | Roots `CYO_SMPREQ.xsd` / `CYO_SMPRES.xsd` + `CDE_UN*_13_1.xsd` | Done |
| 5 | Parse/unparse via Daffodil | `DaffodilParserService` / `DaffodilUnparserService` (Java API) | Done |

### Intentional differences (not defects)

| Topic | Senior tutorial | This project (ACE contract) |
|-------|-----------------|-----------------------------|
| Encoding | `ISO-8859-1` text | **IBM500 (EBCDIC)** |
| Escape | `?` release character | ACE **quote-block** escape (`"..."`) |
| Sample input | Plain `.txt` EDIFACT | Binary `.bin` (EBCDIC) |
| Message | Generic demo (`INVOIC`) | Airline seatmap **SMPREQ / SMPRES** |

**Conclusion:** Same DFDL modeling approach; different wire format because these are exported IBM ACE schemas, not a greenfield tutorial schema.

---

## 2. API flow (what each endpoint does)

```text
PARSE   : SMPREQ.bin (IBM500) → Daffodil → XML infoset → mapped JSON (+ edifact view)
UNPARSE : seat-map response JSON → SMPRES XML → Daffodil → SMPRES.bin (+ edifact view)
PROCESS : SMPREQ.bin → parse → external seat-map API → unparse → SMPRES.bin (binary only)
COMPARE : client SMPRES.bin vs unparsed SMPRES.bin (IBM500 segment compare)
```

- `edifact` on parse/unparse = IBM500-decoded **inspection text** (not a separate generator).
- Process returns binary `SMPRES.bin` (production-style).

---

## 3. API test steps (Postman / curl)

### A. Health
```bash
curl http://localhost:8080/api/v1/dfdl/health
```
**Expect:** `status=UP`, `binaryEncoding=IBM500`, both schemas compiled.

### B. Parse (check EDIFACT view + JSON)
```bash
curl -F "file=@samples/Request_SMPREQ_1.bin" http://localhost:8080/api/v1/dfdl/parse
```
**Check:**
- [ ] `success=true`
- [ ] `edifact` starts with `UNB+` and contains `UNH` / `UNT` / `UNZ`
- [ ] `json` has flight/airport fields (e.g. LAX → DEN style data from sample)
- [ ] `xml` / `infoset` present

### C. Unparse (check EDIFACT view + Base64 binary)
```bash
curl -H "Content-Type: application/json" \
  --data-binary "@samples/Respone_seatmapresponse_3.txt" \
  http://localhost:8080/api/v1/dfdl/unparse
```
**Check:**
- [ ] `success=true`
- [ ] `edifact` starts with `UNB+` (readable SMPRES)
- [ ] `binaryBase64` present, `binaryEncoding=IBM500`
- [ ] Optional: decode Base64 → save as `SMPRES.bin`

### D. Process (binary output only)
```bash
curl -F "file=@samples/Request_SMPREQ_1.bin" \
  -o SMPRES_from_process.bin \
  http://localhost:8080/api/v1/dfdl/process
```
**Check:**
- [ ] Response is file download `SMPRES.bin` (`Content-Type: application/octet-stream`)
- [ ] Headers include `X-DFDL-Binary-Encoding: IBM500`
- [ ] Seat-map API reachable (or `seat-map-api-url=mock` for local)

### E. Compare (client vs generated)
Use UI `/ui/compare` or `POST /api/v1/dfdl/compare` with:
- client sample: `samples/Response_SMPRES_4.bin`
- generated: `SMPRES_from_process.bin` (or decoded unparse Base64)

**Check:**
- [ ] Both decode as IBM500 / start with `UNB+`
- [ ] Segment-level differences reviewed and explained

---

## 4. Optional Daffodil CLI verification

Use **ACE schemas + EBCDIC binaries** (do not feed ISO-8859-1 tutorial text into these schemas).

```bash
# Parse request binary
daffodil parse -s schemas/CYO_SMPREQ.xsd -r SMPREQ \
  -o target/Request_SMPREQ_1.infoset.xml \
  samples/Request_SMPREQ_1.bin
```

```bash
# Unparse response infoset (after obtaining XML from service/logs)
daffodil unparse -s schemas/CYO_SMPRES.xsd -r SMPRES -I xml \
  -o target/SMPRES.generated.bin \
  target/SMPRES.infoset.xml
```

---

## 5. Sign-off questions for senior

1. Confirm we keep **IBM ACE exported schemas** (IBM500) rather than rewriting an ISO-8859-1 tutorial schema.  
2. Confirm ACE escape semantics remain **quote-block**, unless partner contract requires `?` release character.  
3. Confirm parse/unparse `edifact` field is acceptable for **debug/view only**; process stays binary.  
4. Confirm golden compare baseline is `samples/Response_SMPRES_4.bin`.

---

## 6. One-line summary for senior

> Seatmap-service models EDIFACT in DFDL the same way as the guidance (format/escape, `:`, `+`/`'`, UNB…UNZ) using IBM ACE SMPREQ/SMPRES schemas over IBM500 EBCDIC, with Apache Daffodil parse/unparse; the tutorial ISO-8859-1/`?`-escape example is conceptual only and is not the production wire format.
