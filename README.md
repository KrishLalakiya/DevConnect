# DevConnect API (Group A — Lab 01)

Spring Boot REST API for the **Developer** and **Project** modules built from the Group A starter (`ayushsharmasst/DevConnect-2`).

## Setup & Database

- **Java:** 17+ | **Spring Boot:** 4.1.2
- By default, `src/main/resources/application.properties` uses a local file-based H2 database (`./data/devconnect`) with no committed credentials so data persists across restarts.
- To run against PostgreSQL locally:
  ```powershell
  $env:DB_URL = "jdbc:postgresql://localhost:5432/devconnecta"
  $env:DB_USERNAME = "devconnect_a"
  $env:DB_PASSWORD = "<your-local-password>"
  $env:DB_DRIVER = "org.postgresql.Driver"
  .\mvnw.cmd spring-boot:run
  ```
- Run tests: `.\mvnw.cmd test`

## Endpoints

### Developer (`/api/v1/developers`)
- `POST /api/v1/developers` — Create developer (`201`, `400`, `409`)
- `GET /api/v1/developers` — List all developers (`200`)
- `GET /api/v1/developers/{id}` — Get developer by ID (`200`, `404`)
- `PUT /api/v1/developers/{id}` — Full update (`200`, `400`, `404`, `409`)
- `PATCH /api/v1/developers/{id}` — Partial update (`200`, `400`, `404`, `409`)
- `GET /api/v1/developers/search?skill=...&name=...` — Search by skill (`200`, `400`)
- `GET /api/v1/developers/{id}/projects` — List projects for developer (`200`, `404`)

### Project (`/api/v1/projects`)
- `POST /api/v1/projects` — Create project (`201`, `400`, `409`)
- `GET /api/v1/projects` — List all projects (`200`)
- `GET /api/v1/projects/{id}` — Get project by ID (`200`, `404`)
- `PUT /api/v1/projects/{id}` — Full update (`200`, `400`, `404`, `409`)
- `PATCH /api/v1/projects/{id}` — Partial update (`200`, `400`, `404`, `409`)
- `GET /api/v1/projects/search?skill=...` — Search by tech stack skill (`200`, `400`)
- `GET /api/v1/projects/developers/{id}` — List projects for developer (`200`, `404`)
- `DELETE /api/v1/projects/{id}` — Delete project (`204`, `404`)

## DTO Contracts

- **Developer Request (`CreateDeveloperRequestDTO` for POST/PUT, `DeveloperPatchRequestDTO` for PATCH):** `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience` (required on POST/PUT), `githubUrl`, `linkedInUrl`, `skills` (`List<String>`).
- **Developer Response (`DeveloperResponseDTO`):** `id`, `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills`, `activeProjectCount`, `createdAt`, `updatedAt`.
- **Project Request (`ProjectCreateRequestDTO` for POST/PUT, `ProjectPatchRequestDTO` for PATCH):** `projectTitle`, `description`, `ownerId` (required on POST/PUT), `githubUrl`, `techStack` (`List<String>`), `memberIds` (`List<Long>`).
- **Project Response (`ProjectResponseDTO`):** `projectId`, `projectTitle`, `description`, `techStack`, `ownerId`, `ownerName`, `githubUrl`, `members` (`developerId`, `developerName`, `role`, `joinedAt`), `createdAt`.
- **PATCH semantics:** Omitted fields stay unchanged. Explicit `null` on required fields returns `400 Bad Request`; explicit `null` on optional fields/collections clears them.

## Verification

- Verified end-to-end CRUD, PUT, PATCH, skill search, projects-by-developer, duplicate conflicts, and unknown IDs with `.\mvnw.cmd test` (`DevConnectApiIntegrationTests`).
- Postman collection included at `postman/DevConnect-Lab01.postman_collection.json`.
