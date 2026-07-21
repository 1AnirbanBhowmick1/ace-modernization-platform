# seatmap-service

Spring Boot service for the ACE modernization platform. Combines:

1. **JSON seat-map API** (`POST /api/v1/seatmap`) — publishes Kafka events and returns a mock United seat-map response
2. **Apache Daffodil DFDL** (`/api/v1/dfdl/*`) — parses ACE EDIFACT SMPREQ binaries and unparses SMPRES binaries

## Layout

```
apps/seatmap-service/
  schemas/          # DFDL XSDs (CYO_SMPREQ / CYO_SMPRES + includes)
  samples/          # Essential request/response binaries and JSON samples
  src/main/java/.../seatmap/
    controller/     # Platform JSON API
    kafka/          # Kafka producer
    integration/    # United mock client
    dfdl/           # Daffodil parse / unparse / process pipeline
```

## DFDL endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/dfdl/health` | DFDL schema compile status |
| POST | `/api/v1/dfdl/parse` | Upload SMPREQ `.bin` → seat-map request JSON |
| POST | `/api/v1/dfdl/parse/sample/{file}` | Parse a file from `samples/` |
| POST | `/api/v1/dfdl/unparse` | Seat-map response JSON → SMPRES `.bin` |
| POST | `/api/v1/dfdl/process` | Full pipeline: parse → Kafka → seat-map → unparse |
| POST | `/api/v1/dfdl/process/sample/{file}` | Full pipeline using a sample binary |
| POST | `/api/v1/dfdl/compare` | Compare client SMPRES `.bin` vs unparse `.bin` |
| POST | `/api/v1/dfdl/diagnose` | DFDL schema compile (+ optional parse) diagnostics |
| GET | `/ui/compare` | Browser UI for binary compare (`/ui` redirects here) |

Binaries use **EBCDIC IBM037** (ACE-compatible).

## Docker Compose

```bash
docker compose up -d --build seatmap-service
```

Host port is **7000** (maps to container 8080). Schemas/samples are bind-mounted from `./apps/seatmap-service`.

`SEATMAP_API_URL` defaults to `mock` (loads `samples/Respone_seatmapresponse_3.txt`).  
For a real external seat-map API, set in `docker-compose.yml`:

```yaml
SEATMAP_API_URL: http://host.docker.internal:9000/api/seatmap
```

### API usage (upload file in body)

Use form field name **`file`**. On Windows prefer `curl.exe`.

```bash
# 1) Health
curl.exe http://localhost:7000/api/v1/dfdl/health

# 2) Parse only: upload SMPREQ .bin -> seat-map request JSON
curl.exe -X POST http://localhost:7000/api/v1/dfdl/parse ^
  -F "file=@apps/seatmap-service/samples/Request_SMPREQ_1.bin;type=application/octet-stream"

# 3) Unparse only: seat-map response JSON -> SMPRES .bin
curl.exe -X POST http://localhost:7000/api/v1/dfdl/unparse ^
  -H "Content-Type: application/json" ^
  --data-binary "@apps/seatmap-service/samples/Respone_seatmapresponse_3.txt" ^
  -o SMPRES.bin

# 4) Full pipeline (ONE API): .bin -> parse -> seat-map API -> unparse -> .bin
curl.exe -X POST http://localhost:7000/api/v1/dfdl/process ^
  -F "file=@apps/seatmap-service/samples/Request_SMPREQ_1.bin;type=application/octet-stream" ^
  -o SMPRES.bin

# 5) Compare client shared SMPRES vs unparse output
curl.exe -X POST http://localhost:7000/api/v1/dfdl/compare ^
  -F "clientFile=@apps/seatmap-service/samples/Response_SMPRES_4.bin;type=application/octet-stream" ^
  -F "unparseFile=@SMPRES.bin;type=application/octet-stream"

# 6) Diagnose DFDL schema (optional binary for parse probe)
curl.exe -X POST http://localhost:7000/api/v1/dfdl/diagnose
curl.exe -X POST http://localhost:7000/api/v1/dfdl/diagnose ^
  -F "file=@apps/seatmap-service/samples/Request_SMPREQ_1.bin;type=application/octet-stream"

# 7) Compare UI in browser
start http://localhost:7000/ui/compare
```

`/process` flow:

1. Parse uploaded SMPREQ binary  
2. Publish Kafka event  
3. Call seat-map API (`SEATMAP_API_URL`)  
4. Unparse response JSON to SMPRES binary and return it  

Optional shortcut (file already in container `samples/`):

```bash
curl.exe -X POST http://localhost:7000/api/v1/dfdl/parse/sample/Request_SMPREQ_1.bin
curl.exe -X POST http://localhost:7000/api/v1/dfdl/process/sample/Request_SMPREQ_1.bin -o SMPRES.bin
```

Via Kong: `http://localhost:8000/api/v1/...`

### Update / restart Docker after code changes

Because the service uses a bind mount + `mvn spring-boot:run`, most Java changes are picked up after restart:

```bash
# recreate only seatmap-service
docker compose up -d --build --force-recreate seatmap-service

# watch startup / DFDL schema compile
docker compose logs -f seatmap-service
```

If dependencies changed (`pom.xml`), force a clean rebuild:

```bash
docker compose build --no-cache seatmap-service
docker compose up -d --force-recreate seatmap-service
```

