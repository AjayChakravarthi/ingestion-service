# Ingestion Service

## Overview
This service accepts high-throughput ingestion requests, records unique IDs per minute, optionally performs an external HTTP call, and exposes per-minute aggregation metrics.

The application is designed to be **non-blocking**, **thread-safe**, and **scalable**, suitable for high request rates.

---

## Tech Stack
- Java 17
- Spring Boot 4.x
- Spring WebFlux (Reactive)
- Redis (for per-minute deduplication)
- H2 Database (in-memory, for metrics storage)
- JPA / Hibernate
- Reactor Netty
- Maven

---

## How to Build and Run the Application

### Prerequisites
- Java 17
- Maven 3.9
- Redis running on `localhost:6379`

### Build
```bash
mvn clean package
```

### Run
```bash
mvn spring-boot:run
```

Application runs on:
```
http://localhost:8080
```

---

## API Endpoints

### 1. Ingestion Endpoint

**GET** `/api/space/accept`

#### Query Parameters
- `id` (required): unique identifier
- `endpoint` (optional): external HTTP endpoint to call

#### Example API Calls

```bash
curl "http://localhost:8080/api/space/accept?id=101"
```

```bash
curl "http://localhost:8080/api/space/accept?id=110&endpoint=https://httpbin.org/get"
```

#### Response
```
ok
```

---

### 2. Metrics Endpoint

Returns per-minute aggregation results.

**GET** `/api/metrics/minutes`

#### Example API Call
```bash
curl http://localhost:8080/api/metrics/minutes
```

#### Sample Response
```json
[
  {
    "id": 1,
    "minuteStart": "2026-01-01T06:13:00",
    "uniqueIdCount": 0
  },
  {
    "id": 2,
    "minuteStart": "2026-01-01T06:14:00",
    "uniqueIdCount": 1
  },
  {
    "id": 3,
    "minuteStart": "2026-01-01T06:15:00",
    "uniqueIdCount": 1
  }
]
```

---

## Design Decisions and Assumptions

---

### Concurrency and High Throughput Handling
- Implemented using **Spring WebFlux** for non-blocking request handling
- Uses **Reactor Netty** instead of thread-per-request model
- No blocking operations on request threads
- Designed to theoretically support **~10K requests per second**

---

### Per-Minute Deduplication
- Each minute maps to a Redis key:
  ```
  seen:YYYYMMDDHHmm
  ```
- IDs are stored in a Redis **SET**
- Redis commands used:
  ```
  SADD seen:<minute> <id>
  SCARD seen:<minute>
  ```
- Keys are configured with TTL for automatic cleanup

**Result:**
- Same ID in the same minute is counted once
- Same ID in different minutes is counted separately

---

### Multi-Instance Deduplication (Extension 2)
**Implemented**

- Redis acts as a shared centralized store
- Multiple application instances write to the same Redis keys
---

### Aggregation Logic
- A scheduled job runs once per minute
- For each minute:
    - Reads Redis set size
    - Persists the result in the database
    - Logs the aggregation

Example log:
```
2026-01-01T11:45:00.008+05:30  INFO 3244 --- [ingestion-service] [   scheduling-1] c.a.i.service.AggregationService  
       : 2026-01-01T06:14 -> 1 unique ids
```

---

### Error Handling for External HTTP Calls
- External calls are optional
- Implemented using `WebClient`
- Connection and read timeouts configured
- Failures are logged with endpoint and error details

**Behavior:**
- External HTTP call failures do **not** block ingestion
- API always responds quickly with `ok`

---

## Extensions Implemented

| Extension                      | Status |
|--------------------------------|--------|
| Per-minute aggregation         | Implemented |
| Redis-based deduplication      | Implemented |
| Multi-instance deduplication   | Implemented |
| Metrics API                    | Implemented |
| Swagger UI                     | Not implemented (dependency conflicts avoided) |

---

## Notes
- H2 is used for simplicity and demonstration
- Redis TTL ensures automatic cleanup
- `uniqueIdCount = 0` is expected for minutes without traffic

---

## Testing
- APIs tested using Postman and curl
- Redis verified using `redis-cli` and `MONITOR`
- Metrics validated via `/api/metrics/minutes`

Screenshots of Postman requests and Redis output are included in the submission.

submission
