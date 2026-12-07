# Retivio Smart Library

Retivio is a digital-library application with a Spring Boot REST API, an Angular web client in [Retivo-](https://github.com/Dina-Abdelghany/Retivo-), and a companion FastAPI book recommender.

## Architecture

- **API** — Spring Boot 3 and Java 17, organized into controller, DTO, service, repository, model, configuration, and exception layers.
- **Recommendation service** — FastAPI fetches the catalogue from the API, builds a cached TF-IDF matrix over title, author, category, description, and tags, then ranks books by similarity to the submitted search.
- **Web client** — Angular standalone components and HttpClient; communicates with this API through the production `API_BASE_URL` environment setting.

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
| GET | `/api/recommendations/{userId}` | Recommend books; accepts `searchText` and `localIsbns` |
| GET | `/health` | Recommendation-service health (port 8001) |

## Run the complete stack

Requirements: Docker Compose.

```bash
docker compose up --build
```

- API: `http://localhost:8080`
- API documentation: `http://localhost:8080/swagger-ui/index.html`
- Recommendation service: `http://localhost:8001/health`

For the Angular dev server, set `apiBaseUrl: 'http://localhost:8080'` in `src/environments/environment.ts`. Docker Compose allows `http://localhost:4200` through `CORS_ALLOWED_ORIGINS` by default.

## Data and deployment notes

The bundled JSON repositories load data into memory. New user, review, borrowing, and search-log writes reset when the process restarts; this is demo storage rather than durable production persistence. The catalogue endpoint currently returns the full bundled catalogue. Add database-backed repositories and pagination before production-scale use.

The recommender caches the catalogue and TF-IDF matrix for five minutes by default. Recommendations are content-based and transparent; with no search query, the service uses catalogue rating as a fallback. It does not use accounts, external AI providers, or claim personalization from unavailable user-history data.
