# TrimURL: Backend

**A Spring Boot + MySQL URL shortener that creates short links with an expiry date, redirects them, and counts clicks.**

Frontend: [trimurl-frontend](https://github.com/TheRJHub/trimurl-frontend)

## Screenshot

![The url_mapping table in MySQL with short codes, expiry dates and click counts](DB_ss.png)

## Features

- **Shorten any URL**: `POST /api/shorten` returns a 6-character short code
- **Link expiry**: each link has an expiry date (`expiryDays`), and expired links are refused
- **Redirects**: `GET /api/{shortUrl}` answers with an HTTP 302 to the original URL
- **Click analytics**: every redirect increments the link's `clickCount`
- **Persistent storage**: MySQL via Spring Data JPA, with a unique index on the short code
- **CORS enabled** so the React frontend can call it from another origin

## Tech stack

Java 17 · Spring Boot 3.5 · Spring Web · Spring Data JPA · Hibernate · MySQL 8 · Maven

## Setup

**Prerequisites:** JDK 17+ and a running MySQL 8 server.

1. Create the database:
   ```sql
   CREATE DATABASE url;
   ```
2. Set your database credentials as environment variables (defaults shown in brackets):
   ```bash
   export DB_URL=jdbc:mysql://localhost:3306/url   # [jdbc:mysql://localhost:3306/url]
   export DB_USERNAME=root                         # [root]
   export DB_PASSWORD=your_password                # [empty]
   ```
3. Run it:
   ```bash
   ./mvnw spring-boot:run     # Windows: mvnw.cmd spring-boot:run
   ```

The API starts on **http://localhost:8080**. Hibernate creates the `url_mapping` table on first start (`ddl-auto=update`).

## API endpoints

| Method | Path | Body | Response |
|---|---|---|---|
| `POST` | `/api/shorten` | `{ "originalUrl": "https://example.com/very/long", "expiryDays": 7 }` | The saved mapping: `id`, `originalUrl`, `shortUrl`, `clickCount`, `expiryDate` |
| `GET` | `/api/{shortUrl}` | none | `302 Found` with `Location: <originalUrl>`; increments `clickCount` |

Example:

```bash
curl -X POST http://localhost:8080/api/shorten \
  -H "Content-Type: application/json" \
  -d '{"originalUrl":"https://github.com/TheRJHub","expiryDays":7}'
```

## Roadmap

- [ ] User accounts with JWT auth, so each user sees their own links
- [ ] Analytics endpoint (`GET /api/{shortUrl}/stats`): clicks over time, referrer, device
- [ ] Custom aliases and collision-safe short-code generation (Base62)
- [ ] Return `404` / `410 Gone` for unknown and expired links instead of `500`
- [ ] Redis cache for hot redirects
- [ ] Docker Compose (app + MySQL) and deployment on Render
- [ ] Merge with the frontend into a single `trimurl` repo
