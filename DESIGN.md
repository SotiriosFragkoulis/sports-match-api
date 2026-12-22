# Sports Match API — Design and Implementation

## 1. Overview

The application manages two resources: a sports match and the betting odds associated with that match. Both resources expose CRUD operations through a REST API. The service uses a single PostgreSQL database and can run either as a standalone Spring Boot process or as a Docker Compose application.

## 2. Application architecture

A layered monolith is used because the domain is small and the two resources are closely related. A single deployable service keeps development, data consistency, testing and operation straightforward without introducing distributed-system complexity.

```text
HTTP client / Swagger UI
          |
          v
      Controller  <--> Request / response DTOs
          |
          v
       Service    (business rules and transaction boundaries)
          |
          v
      Repository  (Spring Data JPA)
          |
          v
  Hibernate / PostgreSQL
```

| Layer / component | Responsibility |
| --- | --- |
| Controller | Maps HTTP requests, validates request DTOs, calls services and returns HTTP responses. |
| Service | Coordinates business operations, checks resource existence and ownership, and defines transactions. |
| Repository | Handles database access through Spring Data JPA. |
| Entity | Represents the persistence model and its relationships. |
| DTO and mapper | Separate the public JSON contract from the persistence model and map between the two representations. |
| Exception handling | Converts application and request-processing exceptions into consistent HTTP error responses. |
| Configuration | Configures datasource behavior, JSON deserialization and OpenAPI documentation. |

Dependencies are injected through constructors. The service layer is responsible for use cases; controllers do not access the database directly. DTOs prevent clients from directly changing persistence-managed fields and avoid exposing Hibernate entities as the API contract.

## 3. Database design

The relationship is one-to-many: a match can have zero or more odds, while each odd belongs to exactly one match.

```text
matches (1) ------------------ (0..N) match_odds
  id (PK) <------------------------- match_id (FK)
```

### `matches`

| Column | PostgreSQL type | Constraint / meaning |
| --- | --- | --- |
| `id` | `BIGINT` | Generated identity, primary key |
| `description` | `VARCHAR(255)` | Not null |
| `match_date` | `DATE` | Not null |
| `match_time` | `TIME` | Not null; wall-clock time without a time zone |
| `team_a` | `VARCHAR(100)` | Not null |
| `team_b` | `VARCHAR(100)` | Not null |
| `sport` | `SMALLINT` | Not null; check constraint restricts values to 1 and 2 |

### `match_odds`

| Column | PostgreSQL type | Constraint / meaning |
| --- | --- | --- |
| `id` | `BIGINT` | Generated identity, primary key |
| `match_id` | `BIGINT` | Not null; foreign key to `matches.id` |
| `specifier` | `VARCHAR(50)` | Not null |
| `odd` | `NUMERIC(12,4)` | Not null; check constraint requires a value greater than 1 and excludes numeric NaN |

An index on `match_odds.match_id` supports access to the odds of a match and foreign-key-related operations. The foreign key uses `ON DELETE CASCADE`, so deleting a match also deletes its associated odds at the database level.

Flyway owns schema creation and migration history. Hibernate uses `ddl-auto: validate` to check the entity mappings against the database schema rather than generating or altering the schema automatically.

### Persistence choices

- Sport values are mapped explicitly using a JPA attribute converter: Football is `1`, Basketball is `2`. This avoids coupling persisted values to the enum declaration order.
- Odds use Java `BigDecimal` and PostgreSQL `NUMERIC`, avoiding approximate floating-point arithmetic for decimal values.
- Dates and times use `LocalDate` and `LocalTime`. They represent the supplied calendar date and wall-clock time without an implicit time zone.
- The relationship from a match odd to its match is a unidirectional, lazy `@ManyToOne` association. A bidirectional collection is not needed for the implemented use cases; odds are queried through their repository.
- Ownership of an existing odd is immutable through the API. Its update operation changes its specifier and decimal odd value, not its parent match.

## 4. API and business rules

Matches are exposed at `/api/matches`. Odds are nested under `/api/matches/{matchId}/odds`, making their relationship to a match explicit in the API.

Each resource supports list, create, retrieve, update and delete operations. For details and example requests, see [README.md](README.md) and the generated OpenAPI documentation.

The match ID in a nested request determines the parent resource. Individual odds are looked up using both their own ID and their parent match ID. This prevents a request under one match from reading, updating or deleting an odd belonging to another match. Creating and listing odds verify that the parent match exists.

The following rules address requirements not fully specified by the assessment:

| Topic | Implemented decision and rationale |
| --- | --- |
| Match deletion | Cascade delete, since an odd cannot exist independently of a match. |
| Odds validation | The decimal odd must be strictly greater than 1; precision is limited to 12 digits, four of which may be fractional. |
| Specifier uniqueness | No additional unique constraint is imposed. Repeated specifiers or odd values are allowed because the assessment does not define a market model or a uniqueness rule. |
| Match date | Past, current and future dates are accepted; no scheduling restriction is specified. |
| Match time | The API accepts local time values. Second-level precision is sufficient for the assessment; preservation of all fractional-second digits is not part of the contract. |
| Resource creation | Returns HTTP 201, the generated resource representation and a Location header. |
| Resource update | PUT replaces the writable fields of an existing resource; it is not an upsert. |
| Resource deletion | Returns HTTP 204 on successful deletion. Missing resources are reported as HTTP 404. |
| List ordering | Results are ordered by ascending ID for predictable responses. |

## 5. Transactions, validation and error handling

Transaction boundaries are defined at the service layer. Read operations use read-only transactions; write operations use regular transactions. Updates take advantage of Hibernate dirty checking when modifying managed entities. The database-level foreign key and cascade rule preserve referential integrity, including when a match has multiple odds.

Open Session in View is disabled (`spring.jpa.open-in-view: false`). DTO mapping is performed as part of service processing rather than depending on lazy database access during HTTP response serialization.

Validation is applied at the API boundary through request DTOs and Jakarta Bean Validation. Required fields, string lengths, sport codes and decimal odds are checked before persistence. JSON deserialization is configured to reject unknown properties, invalid scalar coercions and trailing tokens. Database constraints independently enforce structural and numeric integrity for persisted data.

A centralized REST exception handler produces Problem Details responses, rather than duplicating error-handling logic in controllers.

| HTTP status | Meaning |
| --- | --- |
| 400 Bad Request | Malformed JSON, invalid field values, validation failures or malformed path parameters. |
| 404 Not Found | Missing match or odd, including an odd requested under the wrong parent match. |
| 405 Method Not Allowed | Unsupported HTTP method for a mapped path. |
| 415 Unsupported Media Type | Unsupported request content type where a body is required. |
| 500 Internal Server Error | Unexpected server-side failure; internal exception details are not exposed to the client. |

Bean validation failures include field-level error information. Unexpected exceptions are logged server-side for troubleshooting and return a generic error message.

## 6. Testing strategy

| Test level | Scope |
| --- | --- |
| Unit tests | Service logic, resource lookups, updates, deletes, parent ownership and sport conversion. |
| MVC tests | Request validation, JSON deserialization, path parameters and HTTP error mapping. |
| Persistence mapping tests | JPA mappings against PostgreSQL and the migrated schema. |
| Integration tests | End-to-end CRUD through MockMvc, database persistence, wrong-parent access, cascade deletion, allowed duplicates and database constraints. |
| API documentation test | Availability of the OpenAPI specification and documented creation responses. |

Unit tests isolate service dependencies using Mockito. PostgreSQL-backed tests use Testcontainers to exercise the actual database engine, Flyway migrations and JPA mappings without depending on the development database. The full suite is executed using the Maven `verify` lifecycle. Integration tests exercise actual service transactions and database constraints rather than replacing persistence with an in-memory database.

## 7. Deployment and configuration

The Dockerfile uses separate Java 21 JDK build and JRE runtime stages. Only the executable application JAR is copied from the build stage into the runtime stage, and the application runs as a non-root user. The verification build runs Maven tests separately from image creation, so the image build does not require access to the Docker socket for Testcontainers.

Docker Compose starts PostgreSQL and the application on a shared network. The application uses the `db` service name to reach PostgreSQL. A database health check controls startup order, and a named volume preserves PostgreSQL data between container recreations.

Datasource settings are supplied through environment variables. Real credentials are kept outside the repository and Docker build context. `.env.example` documents the variables needed for local Compose execution. Host ports are bound to loopback addresses for local evaluation.
