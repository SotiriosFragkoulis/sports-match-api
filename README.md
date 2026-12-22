# Sports Match API

A RESTful web service for managing sports matches and their associated betting odds. The API supports full CRUD operations for both resources, using PostgreSQL for persistent storage.

## Technology stack

- Java 21 and Spring Boot 4.2.0 (Spring MVC)
- Maven (Maven Wrapper included)
- Spring Data JPA and Hibernate
- PostgreSQL 16 and Flyway
- Jakarta Bean Validation
- Springdoc OpenAPI and Swagger UI
- JUnit Jupiter, Mockito, MockMvc and Testcontainers
- Docker and Docker Compose

See [DESIGN.md](DESIGN.md) for the architecture, database model, business rules and implementation decisions.

## Quick start with Docker

### Prerequisites

- Docker Engine or Docker Desktop with Docker Compose v2.
- Ports `8080` and `5432` available on the host.
- Internet access for the initial image and dependency downloads.

Java and Maven do not need to be installed on the host when running the full application with Docker Compose.

### 1. Configure the database password

From the repository root, copy the example environment file **once**:

```powershell
# Windows PowerShell
Copy-Item .env.example .env
```

```bash
# Linux / macOS
cp .env.example .env
```

Open `.env` and replace the example value of `DB_PASSWORD` with a local database password. Do not commit `.env`.

If a PostgreSQL volume already exists, use the password with which it was initialized. Setting a different environment variable does not change the existing database user's password. An exported `DB_PASSWORD` in the current shell takes precedence over `.env` for Compose interpolation.

### 2. Start the application

```bash
docker compose up --build -d
docker compose ps
```

The `db` service runs PostgreSQL and the `app` service builds and runs the Spring Boot application. Compose waits for the database health check before starting the application. Flyway manages the database schema automatically at application startup.

To view application logs and confirm that startup has completed:

```bash
docker compose logs -f app
```

### 3. Explore the API

| Resource | URL |
| --- | --- |
| REST API | http://localhost:8080/api/matches |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |

Use Swagger UI's **Try it out** feature to send requests to the running application.

### 4. Stop the application

```bash
docker compose down
```

The PostgreSQL named volume retains data between restarts and container recreation. Do not add `-v` unless you intend to delete that database volume and its data.

## Run locally for development

For development and debugging, PostgreSQL can run in Docker while the application runs directly on the host. This mode requires JDK 21 and Docker; the included Maven Wrapper supplies Maven. Stop the full Compose stack first if it is running, so that port `8080` is free.

Windows (PowerShell):

```powershell
$env:DB_PASSWORD = Read-Host "Local database password"
docker compose up -d db
.\mvnw.cmd spring-boot:run
```

Linux / macOS (Bash; run `chmod +x mvnw` first if the wrapper is not executable):

```bash
read -rsp 'Local database password: ' DB_PASSWORD; echo
export DB_PASSWORD
docker compose up -d db
./mvnw spring-boot:run
```

Use the password configured for the database. The `.env` file is read by Docker Compose, not automatically by a standalone Spring Boot process. Set `DB_PASSWORD` in the environment of the application process, including the IDE run configuration when launching from an IDE.

### Application configuration

| Environment variable | Default / purpose |
| --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/sportsmatch` for local execution |
| `DB_USERNAME` | `sportsmatch` |
| `DB_PASSWORD` | Required; no default password |

Compose sets `DB_URL` to `jdbc:postgresql://db:5432/sportsmatch` for communication between containers. Host ports are published on the loopback interface for local use.

## REST API

All paths below are relative to `http://localhost:8080`. Path placeholders denote the relevant resource IDs.

### Matches

| Method | Path | Purpose | Success |
| --- | --- | --- | --- |
| GET | `/api/matches` | List matches | 200 |
| POST | `/api/matches` | Create a match | 201 |
| GET | `/api/matches/{matchId}` | Retrieve a match | 200 |
| PUT | `/api/matches/{matchId}` | Update a match | 200 |
| DELETE | `/api/matches/{matchId}` | Delete a match and its associated odds | 204 |

### Match odds

| Method | Path | Purpose | Success |
| --- | --- | --- | --- |
| GET | `/api/matches/{matchId}/odds` | List odds for a match | 200 |
| POST | `/api/matches/{matchId}/odds` | Create an odd for a match | 201 |
| GET | `/api/matches/{matchId}/odds/{oddId}` | Retrieve an odd | 200 |
| PUT | `/api/matches/{matchId}/odds/{oddId}` | Update an odd | 200 |
| DELETE | `/api/matches/{matchId}/odds/{oddId}` | Delete an odd | 204 |

Both POST endpoints return the created resource and a `Location` header. PUT requests supply the complete set of writable fields. DELETE returns an empty response body.

### Example requests

Create a match with `POST /api/matches` using `Content-Type: application/json`:

```json
{
  "description": "Olympiacos vs Panathinaikos",
  "matchDate": "2027-01-15",
  "matchTime": "20:30:00",
  "teamA": "Olympiacos",
  "teamB": "Panathinaikos",
  "sport": 2
}
```

The `sport` field accepts numeric codes `1` (Football) and `2` (Basketball). A match date may be in the past, present or future.

Use the ID returned by the match creation request in `POST /api/matches/{matchId}/odds`:

```json
{
  "specifier": "X",
  "odd": 1.50
}
```

The API requires decimal odds greater than `1`, with at most eight integer digits and four fractional digits. Specifiers are non-blank strings of up to 50 characters. The same specifier or odd value may appear more than once for a match.

The OpenAPI specification describes request and response schemas. Error responses include `400 Bad Request` for invalid input, `404 Not Found` for missing resources, and a generic `500 Internal Server Error` for unexpected failures. Validation errors and missing resources use Spring's Problem Details response format.

## Testing and building

The test suite includes unit tests, Spring MVC tests, JPA mapping checks and integration tests backed by a real PostgreSQL Testcontainers instance. The integration tests do not require a running development database or a locally configured database password. Docker Engine must be running to execute the PostgreSQL-backed tests.

From the repository root, with JDK 21 installed:

```powershell
# Windows
.\mvnw.cmd clean verify
```

```bash
# Linux / macOS
./mvnw clean verify
```

The Maven build produces `target/sports-match-api-0.0.1-SNAPSHOT.jar`.

The Dockerfile uses a multi-stage build and skips test execution during image creation; run `clean verify` separately as shown above to execute the entire suite.