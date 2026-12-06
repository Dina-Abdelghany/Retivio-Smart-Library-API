# Retivio Smart Library API

Spring Boot REST API for the Retivio digital library. This repository contains the backend only; the Angular client is maintained separately.

## Architecture

The backend uses a layered structure:

- `controller`: HTTP routes and request validation
- `dto/request`: validated API input models
- `service`: application rules and request-to-domain mapping
- `repository`: repository contracts and JSON-backed implementations
- `model`: domain and response models
- `config`: CORS and HTTP client configuration
- `exception`: API error mapping and not-found errors

Controllers delegate to services. Services depend on repository interfaces so the JSON implementation can later be replaced without changing the API layer.

## Features

- List books and retrieve a book by ISBN
- Create users and reviews, and read users, reviews, and borrowing history
- Request book recommendations from a companion Python service
- Load the bundled library dataset from JSON files in `src/main/resources/data`

## API

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/api/books` | List books |
| GET | `/api/books/{isbn}` | Find a book by ISBN |
| GET / POST | `/api/users` | List or create users |
| GET | `/api/users/{id}` | Find a user |
| GET / POST | `/api/reviews` | List or create reviews |
| GET / POST | `/api/borrow_history` | List or add borrowing records |
| POST | `/api/search_logs` | Record a search |
| GET | `/api/recommendations/{userId}` | Request recommendations; optional `searchText` and `localIsbns` parameters |

Invalid user, review, and borrow-record input returns HTTP 400 with a validation message. Missing books or users return HTTP 404.

## Data and deployment notes

The JSON repositories load their data into memory at startup. New users, reviews, borrowing records, and search logs are kept in memory only and reset when the process restarts. This storage is suitable for a demo, not a production deployment. Replace the repository implementations with a database-backed adapter before relying on durable writes or multiple application instances.

The book dataset is loaded from a bundled JSON file and the current books endpoint returns the full list. A production-scale catalogue should use database queries and pagination.

CORS origins are configured through `CORS_ALLOWED_ORIGINS` as a comma-separated list. The recommendation service URL is configured through `RECOMMENDATIONS_BASE_URL`; the default is `http://localhost:8001`.

## Run locally

Requirements: JDK 17.

```bash
./mvnw spring-boot:run
```

The Springdoc UI is available at `http://localhost:8080/swagger-ui/index.html`.

Run the existing tests with:

```bash
./mvnw test
```
