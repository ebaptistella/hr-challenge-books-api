# Advanced Spring Boot Challenge — HackerRank Style

## Overview

Implement a **REST API for a book catalog** with advanced Spring Boot features: audit filter, custom metrics, Swagger documentation, and standardized error handling. The challenge evaluates **Spring Boot (Advanced)** level skills on HackerRank.

---

## Objective

Build a service that:

1. **REST API** — Full CRUD for books with validation
2. **Custom filter** — Log all requests (audit) in structured form
3. **Spring Boot Actuator** — Expose custom metrics (book count by status)
4. **Documentation** — Swagger/OpenAPI with descriptions and examples
5. **Error handling** — Standardized responses (HTTP status + JSON) for not found and validation errors

---

## Input / Data model

### Book

| Field           | Type    | Required   | Description                          |
|----------------|---------|------------|--------------------------------------|
| id             | Long    | (generated)| Unique identifier                    |
| title          | String  | Yes        | Book title (max 200)                 |
| author         | String  | Yes        | Author name (max 100)                 |
| isbn           | String  | Yes        | Unique ISBN-13 (max 13)               |
| status         | Enum    | Yes        | `AVAILABLE`, `BORROWED`, `RESERVED`   |
| publicationYear| Integer | No         | Publication year (1900–2100)          |

### Expected endpoints

| Method | URI               | Description                    |
|--------|-------------------|--------------------------------|
| GET    | /api/books        | List all (query: `?status=`)   |
| GET    | /api/books/{id}   | Find by ID                     |
| POST   | /api/books        | Create book                    |
| PUT    | /api/books/{id}   | Update book                    |
| DELETE | /api/books/{id}   | Delete book                    |

---

## Output / Response format

### Success (200/201)

- GET list: `{ "content": [ ... ], "totalElements": N }`
- GET by ID / POST / PUT: `Book` object as JSON
- DELETE: 204 No Content (no body)

### Standard error (4xx/5xx)

```json
{
  "timestamp": "2025-03-07T12:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Book with id 999 not found",
  "path": "/api/books/999"
}
```

- **404** — Book not found (GET by ID, PUT, DELETE)
- **400** — Invalid data (Bean Validation)
- **409** — Conflict (e.g. ISBN already registered on POST/PUT)

---

## Technical requirements

### 1. Audit filter

- Implement a **Filter** (or `OncePerRequestFilter`) that:
  - Intercepts only requests to `/api/**`
  - Logs (INFO): HTTP method, URI, response status and processing time in ms
  - Example log: `AUDIT | GET /api/books | 200 | 45ms`

### 2. Actuator and custom metric

- Enable **Spring Boot Actuator** (endpoints: `health`, `info`, `metrics`).
- Register a **custom metric**: `books.by.status` (counter per enum `status` value).
- This metric must be updated whenever a book is created, updated or deleted.

### 3. Swagger/OpenAPI documentation

- Configure **SpringDoc** (or Swagger 2) at `/v3/api-docs` and UI at `/swagger-ui.html`.
- Ensure all `/api/books` endpoints are documented with:
  - Short description
  - Request/response examples for POST and PUT

### 4. Database

- Use **H2** in-memory (default or `dev` profile).
- **Spring Data JPA** with `Book` entity and repository.
- Enforce **ISBN uniqueness** (constraint or service validation).

---

## Examples

### POST /api/books

**Request:**

```json
{
  "title": "Domain-Driven Design",
  "author": "Eric Evans",
  "isbn": "9788550800653",
  "status": "AVAILABLE",
  "publicationYear": 2016
}
```

**Response (201):**

```json
{
  "id": 1,
  "title": "Domain-Driven Design",
  "author": "Eric Evans",
  "isbn": "9788550800653",
  "status": "AVAILABLE",
  "publicationYear": 2016
}
```

### GET /api/books?status=AVAILABLE

**Response (200):**

```json
{
  "content": [
    {
      "id": 1,
      "title": "Domain-Driven Design",
      "author": "Eric Evans",
      "isbn": "9788550800653",
      "status": "AVAILABLE",
      "publicationYear": 2016
    }
  ],
  "totalElements": 1
}
```

### GET /api/books/999

**Response (404):**

```json
{
  "timestamp": "2025-03-07T12:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Book with id 999 not found",
  "path": "/api/books/999"
}
```

---

## Evaluation criteria

| Criterion              | Weight | Description |
|------------------------|--------|-------------|
| CRUD and validation    | 25%    | Correct endpoints, Bean Validation, unique ISBN |
| Audit filter           | 20%    | Log with method, URI, status and time for /api/** |
| Actuator + metric      | 20%    | health/metrics available and `books.by.status` |
| Swagger/OpenAPI        | 15%    | Documentation accessible with examples |
| Error handling         | 20%    | 404, 400 and 409 with standard JSON |

---

## How to run

Requirements: **Java 17+**, **Maven 3.6+**.

```bash
mvn spring-boot:run
```

- API: `http://localhost:8080/api/books`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Actuator: `http://localhost:8080/actuator/health`, `http://localhost:8080/actuator/metrics/books.by.status`
- H2 Console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:booksdb`)

---

## How to deliver

1. **Spring Boot 3.x** project (Java 17+).
2. Include a **README** with run instructions (`mvn spring-boot:run` or equivalent).
3. Optional: automated tests (JUnit 5 + MockMvc or RestAssured) for the endpoints.

---

## Skills assessed (aligned with HackerRank)

- Build a robust REST API with Spring Boot
- Define a custom filter (Spring Boot Filter)
- Enable Spring Boot Actuator and register custom metrics
- Generate REST API documentation (Swagger/OpenAPI)
- Implement exception handling and standardized error responses

Good luck!
