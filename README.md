# Dish Suitability API

A Spring Boot REST API that scores how suitable a dish is for a given time of day.

---

## Quick start

### Prerequisites

| Tool | Minimum version |
|------|----------------|
| Docker | 24+ |
| Docker Compose | 2.20+ (V2 CLI) |
| Java (local run only) | 21 |
| Maven (local run only) | 3.9 |

---

## Running with Docker Compose (recommended)

```bash
# 1. Clone the repository
git clone https://github.com/your-org/dish-suitability.git
cd dish-suitability

# 2. Build the image and start the container
docker compose up --build

# 3. Verify the service is healthy
curl http://localhost:8080/health
# → {"status":"UP"}

# 4. Try the main endpoint
curl -X POST http://localhost:8080/dish-suitability \
  -H "Content-Type: application/json" \
  -d '{"time":"08:30","dish":"Pancakes"}'
# → {"score":10}

# 5. Stop the service
docker compose down
```

The container exposes **port 8080** on the host. Change the host port by editing `docker-compose.yml`:

```yaml
ports:
  - "9090:8080"   # host:container
```

---

## Running locally (without Docker)

```bash
# Run tests
mvn verify

# Start the application
mvn spring-boot:run

# Or build a JAR first, then run it
mvn package -DskipTests
java -jar target/dish-suitability-1.0.0.jar
```

---

## API reference

### `POST /dish-suitability`

Returns a suitability score (0–10) for a dish at a given time.

**Request**

```json
{
  "time": "08:30",
  "dish": "Pancakes"
}
```

| Field | Type | Constraints |
|-------|------|-------------|
| `time` | string | Required. 24-hour `HH:mm` format. |
| `dish` | string | Required. One of: `Pancakes`, `Chicken`, `IceCream`. |

**Response `200 OK`**

```json
{ "score": 10 }
```

**Error responses**

| Status | When |
|--------|------|
| `400 Bad Request` | Missing/blank field or invalid time format |
| `422 Unprocessable Entity` | Dish name not in accepted list |
| `500 Internal Server Error` | Unexpected server error |

Error body shape:

```json
{
  "status": 400,
  "error": "Validation failed",
  "messages": ["time: time must be in HH:mm format (00:00–23:59)"]
}
```

### `GET /health`

Liveness probe used by Docker and orchestration platforms.

**Response `200 OK`**

```json
{ "status": "UP" }
```

---

## CI/CD flow

The workflow lives in `.github/workflows/ci-cd.yml` and runs on every push and pull request.

```
Pull Request / Push to main
        │
        ▼
┌───────────────┐
│  1. Test      │  mvn verify — unit tests must pass before anything else runs
└──────┬────────┘
       │ (main branch only)
       ▼
┌───────────────┐
│  2. Docker    │  Multi-stage build → push tagged image to GitHub Container Registry
│  Build & Push │  Tags: latest + sha-<commit>  (immutable SHA tag for rollbacks)
└──────┬────────┘
       │ (main branch only, requires "production" environment approval)
       ▼
┌───────────────┐
│  3. Deploy    │  SSH into the production host, docker compose pull && up -d
└───────────────┘
```

### Extending the pipeline

- **Staging environment** — add a second deploy job that targets a staging host and runs before production, with a manual approval gate between the two.
- **Integration / smoke tests** — spin up the container in the CI runner (`docker compose up -d`), run `curl` or a test suite against it, then `docker compose down`.
- **Security scanning** — insert a [Trivy](https://github.com/aquasecurity/trivy-action) step after the Docker build to scan the image for CVEs before pushing.
- **Secrets management** — replace plaintext environment variables with a vault (AWS Secrets Manager, HashiCorp Vault) and inject them at deploy time.

---

## Design choices and assumptions

### Scoring model

Each dish owns its scoring logic through the **Strategy pattern**. The `Dish` enum holds a reference to a `ScoringStrategy` implementation; calling `dish.score(hour)` delegates to it. Adding a new dish requires only a new enum constant and a new scorer class — no other files change.

Scores are based on conventional meal-time conventions (breakfast, lunch, dinner windows) and are intentionally simple so they can be replaced or loaded from configuration without touching the architecture.

### Input validation

Validation is declarative (`@NotBlank`, `@Pattern`) on the request record. The time regex enforces valid 24-hour `HH:mm` strings at the HTTP boundary, so the service layer can safely parse without additional guards. The `GlobalExceptionHandler` converts every known exception type to a structured JSON error body with an appropriate HTTP status.

### Docker image design

The Dockerfile uses a **two-stage build**:

1. **Builder stage** (`maven:3.9.6-eclipse-temurin-21-alpine`) — compiles and packages the JAR. Maven's local repository is populated during `dependency:go-offline` so that subsequent builds with unchanged `pom.xml` skip the download step entirely (Docker layer cache).
2. **Runtime stage** (`eclipse-temurin:21-jre-alpine`) — copies only the JAR. The JRE image is ~100 MB smaller than the JDK image and contains no compiler toolchain.

The container runs as a **non-root user** (`appuser`) to reduce the blast radius of any container escape.

JVM flags `UseContainerSupport` and `MaxRAMPercentage=75.0` let the JVM respect cgroup memory limits rather than sizing the heap against total host RAM — important in memory-constrained environments.

### Assumptions

- A single application instance is sufficient for the current scale; horizontal scaling would be added via a load balancer or Kubernetes `Deployment` replicas.
- No persistence layer is needed — scoring is purely stateless computation.
- Port `8080` is the default; it is overridable via the `PORT` environment variable without rebuilding the image.
