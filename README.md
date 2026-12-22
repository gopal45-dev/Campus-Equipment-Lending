# Campus Equipment Lending (Lab 02)

Spring Boot REST API for managing campus lending desks (`LendingDeskProfile`) and individual physical equipment units (`EquipmentItem`).

## Setup & Run

- **Java:** 17+
- **Database:** File-based H2 (`jdbc:h2:file:./data/campus_equipment_lending`) so records persist across restarts.

```bash
mvn spring-boot:run
```

## Endpoints

### Lending Desk Profiles (`/api/profiles`)
- `POST /api/profiles` — Create a lending desk profile (`201 Created`, `409 Conflict` on duplicate email)
- `GET /api/profiles` — List all profiles (`200 OK`)
- `GET /api/profiles/{id}` — Get profile by ID (`200 OK`, `404 Not Found`)
- `PUT /api/profiles/{id}` — Replace full editable state (`200 OK`, `404 Not Found`, `409 Conflict`)
- `PATCH /api/profiles/{id}` — Partial update; `null` fields are ignored and existing values are preserved (`200 OK`)
- `GET /api/profiles/search?tag=media` — Case-insensitive tag search (`200 OK`)

### Equipment Items (`/api/listings`)
- `POST /api/listings` — Create an equipment item under an existing profile (`201 Created`, `404 Not Found` if owner missing)
- `GET /api/listings` — List all equipment items (`200 OK`)
- `GET /api/listings/{id}` — Get item by ID (`200 OK`, `404 Not Found`)
- `PUT /api/listings/{id}` — Replace full editable state (`200 OK`, `404 Not Found`)
- `PATCH /api/listings/{id}` — Partial update; `null` fields are ignored (`200 OK`)
- `GET /api/listings/search?tag=camera` — Case-insensitive tag search (`200 OK`)
- `GET /api/listings/by-owner/{ownerId}` — List items by owner profile ID (`200 OK`, `404 Not Found` if owner missing)
