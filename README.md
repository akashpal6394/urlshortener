# URL Shortener (Java / Spring Boot)

A local, no-deployment-needed URL shortener backend. Runs entirely on your machine
with an embedded H2 database (file-based, so data survives restarts).

## How the shortening works

Each submitted URL is saved to get an auto-increment `id` from the database.
That `id` is then converted into a short, URL-safe string using a **Base64
positional numeral system** (64-symbol alphabet: `A-Z a-z 0-9 - _`), similar to
how you'd convert a decimal number into hexadecimal, just with 64 digits instead
of 16. See `util/Base64Codec.java`.

Example: id `1` → `b`, id `1000000` → a 4-5 character code — much shorter than
the numeric id itself, unique by construction (since it's derived from a unique
DB id), and reversible (you can decode a short code back to its id, though the
app doesn't need to since it stores the code directly).

## Prerequisites

- Java 17+ (`java -version`)
- Maven 3.6+ (`mvn -version`) — or use the included `./mvnw` wrapper if you add one
- No database server, no Docker, nothing external needed — H2 runs embedded.

## Setup & Run

```bash
cd url-shortener

# Build and run tests
mvn clean test

# Run the app
mvn spring-boot:run
```

The app starts on **http://localhost:8080**.

On first run it creates a `data/urlshortener.mv.db` file in the project folder —
that's your persistent database. Delete that file any time to reset.

## API

### 1. Shorten a URL
```bash
curl -X POST http://localhost:8080/api/v1/shorten \
  -H "Content-Type: application/json" \
  -d '{"url": "https://www.example.com/some/very/long/path?query=123"}'
```
Response:
```json
{
  "shortCode": "b",
  "shortUrl": "http://localhost:8080/b",
  "originalUrl": "https://www.example.com/some/very/long/path?query=123"
}
```

### 2. Use the short URL (redirects)
```bash
curl -i http://localhost:8080/b
# HTTP/1.1 302 Found
# Location: https://www.example.com/some/very/long/path?query=123
```
Or just paste `http://localhost:8080/b` into a browser — it will redirect you.

### 3. Check stats (click count, created date)
```bash
curl http://localhost:8080/api/v1/stats/b
```
```json
{
  "shortCode": "b",
  "originalUrl": "https://www.example.com/some/very/long/path?query=123",
  "clickCount": 1,
  "createdAt": "2026-07-25T10:15:30"
}
```

### Re-shortening the same URL
Submitting the same `url` again returns the **same** short code instead of
creating a duplicate row (see `UrlShortenerService.shorten`).

## Inspecting the database directly

Visit **http://localhost:8080/h2-console** while the app is running.
- JDBC URL: `jdbc:h2:file:./data/urlshortener`
- User: `sa`, Password: (blank)

## Project structure

```
src/main/java/com/example/urlshortener/
  UrlShortenerApplication.java       - entry point
  controller/UrlController.java      - POST /api/v1/shorten, GET /api/v1/stats/{code}
  controller/RedirectController.java - GET /{code} -> 302 redirect
  service/UrlShortenerService.java   - core business logic
  repository/UrlMappingRepository.java
  entity/UrlMapping.java
  dto/                               - request/response records
  util/Base64Codec.java              - the encoding scheme
  exception/                         - custom exception + global handler
src/test/java/.../Base64CodecTest.java
```

## Extending it

- **Custom aliases**: let users pick their own short code (add a `customCode`
  field to `ShortenRequest`, check uniqueness before saving).
- **Expiry**: add an `expiresAt` field and check it in `resolve()`.
- **Rate limiting**: add a filter or use `bucket4j`.
- **Auth**: add Spring Security if you want per-user URL ownership.
