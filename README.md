# Neon Ark Intake Tracker

Internal tooling for the Neon Ark Admin Warden Onboarding System. This repo spans multiple projects built across a college Modern Programming course, each building on the last.

---

## Repository Structure

```
neon-ark-intake-tracker/
├── backend/          # Spring Boot REST API (Projects 1–3)
├── cli/              # Java CLI console client (Project 4)
├── warden_onboarding.sql  # Database schema + seed data
└── docker-compose.yml     # PostgreSQL container for local dev
```

---

## backend/

A Spring Boot REST API managing **Creatures** and **Habitats** inside the Neon Ark facility.

**Stack:** Java, Spring Boot, Spring Data JPA, Flyway, PostgreSQL

**Key endpoints:**
- `GET /api/creatures` — list all creatures (active by default, pass `?includeRemoved=true` for soft-deleted)
- `POST /api/creatures` — register a new creature
- `PUT /api/creatures/{id}` — update a creature
- `DELETE /api/creatures/{id}` — soft delete (sets `removed_at`, never hard deletes)
- `GET /api/habitats`, `POST /api/habitats`, etc.

**Database migrations** live in `backend/src/main/resources/db/migration/` and run automatically via Flyway on startup.

**To run the backend:**
```bash
# Start the database first
docker-compose up -d

# Then run the Spring Boot app
cd backend
./gradlew bootRun
```

---

## warden_onboarding.sql

The database schema designed for the Admin Warden Onboarding System (Project 3). Run this against any PostgreSQL instance to build the schema from scratch.

**Tables:**
- `identifier_types` — Badge, Passport, Visa
- `roles` — Admin, Field, Rift, Trainer, Astral
- `clearance_levels` — Alpha, Omega, Eclipse
- `employment_statuses` — Active, OnLeave, Terminated
- `wardens` — core staff records; uniqueness enforced on `(identifier_type_id, identifier_value)` and `email`
- `certifications` — certification types
- `warden_certifications` — junction table linking wardens to certifications

```bash
psql -U <user> -d <database> -f warden_onboarding.sql
```

---

## cli/

A **Java CLI console application** (Project 4) that simulates a real front-end client for the Warden onboarding system. No database, no backend, no file writing — it behaves as if all downstream systems exist.

**Stack:** Pure Java, no external dependencies

### What it does

- Presents the full Admin Warden Onboarding menu structure with all submenus
- **Fully implements** two actions end-to-end:
  - **Add New Warden** — collects all fields, validates inputs, prevents duplicates, prints a simulated HTTP request with JSON payload, registers the warden in session memory
  - **View All Wardens** — loads 20 seed wardens from `wardens.csv` (read-only), displays them in a formatted table with correct database field headers
- **Simulates** all other actions — each menu option explains what it would do, what it would validate, and what HTTP request it would send, without actually executing anything

### Running it

```bash
cd cli
./run.sh
```

This compiles all Java sources and launches the console. Requires Java to be installed.

### Structure

```
cli/
├── src/org/neonark/cli/
│   ├── Main.java                  # Entry point
│   ├── ConsoleApp.java            # Main menu loop
│   ├── model/Warden.java          # Data model matching DB schema
│   ├── service/WardenService.java # CSV loader + in-memory session state
│   ├── ui/
│   │   ├── AddWardenFlow.java     # Fully implemented
│   │   ├── ViewWardensFlow.java   # View All fully implemented; others simulated
│   │   ├── UpdateWardenFlow.java  # All simulated
│   │   ├── CertificationsFlow.java# All simulated
│   │   └── DeactivateFlow.java    # All simulated
│   └── util/
│       ├── Validator.java         # All field validation rules
│       └── TablePrinter.java      # Dynamic column-width table renderer
└── wardens.csv                    # 20 seed Warden records (read-only)
```

### Validation enforced on Add New Warden

| Field | Rule |
|---|---|
| First Name | Required, cannot be blank |
| Last Name | Optional |
| Email | Required, valid format, unique across all wardens |
| Identifier Type | Must be `Badge`, `Passport`, or `Visa` |
| Identifier Value | Required, unique as `(type, value)` pair |
| Role | Must be `Admin`, `Field`, `Rift`, `Trainer`, or `Astral` |
| Employment Status | Must be `Active`, `OnLeave`, or `Terminated` |
| Clearance Level | Must be `Alpha`, `Omega`, or `Eclipse` |
| Start Date | Required, `YYYY-MM-DD` format |
| End Date | Optional, `YYYY-MM-DD` format if provided |

All validation failures re-prompt with a plain-English error message — no raw Java exceptions shown to the user.
