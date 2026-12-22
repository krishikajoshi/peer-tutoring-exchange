# Peer Tutoring Exchange

A Spring Boot REST API for a directory of tutors and their tutoring offers.
Each tutor profile can publish many offers, and every offer belongs to
exactly one tutor. Learners can browse profiles and offers and search them
by subject or topic tag.

This is the Lab 02 foundation: two persisted modules (tutor profiles and
tutoring offers) with DTO-based APIs. Bookable slots, booking requests and
authentication belong to later labs and are not part of this submission.

## Tech stack

- Java 21
- Spring Boot 3.5.16 (Spring Web, Spring Data JPA, Bean Validation)
- Maven (wrapper included, no local Maven install needed)
- H2 file database by default; PostgreSQL supported through a profile

## Project structure

```text
src/main/java/edu/sst/peertutoringexchange
├── PeerTutoringExchangeApplication.java
├── controller/   REST controllers (/api/profiles, /api/listings)
├── service/      business logic; controllers delegate here
├── repository/   Spring Data JPA repositories
├── entity/       TutorProfile, TutoringOffer
└── dto/          create / replace / patch request DTOs and response DTOs
```

Requests flow controller → service → repository. Entities stay in the
service and persistence layers; the API only accepts and returns DTOs.

## Running the application

Prerequisite: JDK 21.

```bash
./mvnw spring-boot:run
```

The API starts on <http://localhost:8080>.

### Database

By default the app uses an H2 database stored in a file at
`./data/peer-tutoring-exchange`, so records survive a restart. Hibernate
creates and updates the schema (`ddl-auto=update`). Delete the `data/`
folder to start again with an empty database.

To use PostgreSQL instead, start a database (for example with Docker):

```bash
docker run --name peer-tutoring-db \
  -e POSTGRES_DB=peer_tutoring_exchange \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 -d postgres
```

Then run the app with the `postgres` profile:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

Connection settings come from environment variables with local defaults:
`DB_HOST` (localhost), `DB_PORT` (5432), `DB_NAME`
(peer_tutoring_exchange), `DB_USERNAME` (postgres), `DB_PASSWORD`
(postgres). See `src/main/resources/application-postgres.properties`.

### Running the tests

```bash
./mvnw test
```

Tests use a throwaway in-memory H2 database, so they never touch the real
data file.

## API

### Tutor profiles

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/api/profiles` | Create a tutor profile (201) |
| GET | `/api/profiles` | List all tutor profiles |
| GET | `/api/profiles/{id}` | Get one tutor profile |
| PUT | `/api/profiles/{id}` | Replace a profile (full editable state) |
| PATCH | `/api/profiles/{id}` | Update only the supplied fields |
| GET | `/api/profiles/search?tag=java` | Profiles with the given subject tag |

### Tutoring offers

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/api/listings` | Create a tutoring offer (201) |
| GET | `/api/listings` | List all tutoring offers |
| GET | `/api/listings/{id}` | Get one tutoring offer |
| PUT | `/api/listings/{id}` | Replace an offer (full editable state) |
| PATCH | `/api/listings/{id}` | Update only the supplied fields |
| GET | `/api/listings/search?tag=collections` | Offers with the given topic tag |
| GET | `/api/listings/by-owner/{ownerId}` | Offers belonging to one tutor |

Status codes: `201` for creates, `200` for reads and updates, `400` for
invalid input, `404` for a missing profile, offer or owner, and `409` when
a contact email is already in use. A search or list with no matches returns
an empty array (`[]`).

Tag search matches a complete tag and ignores letter case, so
`?tag=JAVA`, `?tag=Java` and `?tag=java` all find a profile tagged `java`.
Tags are stored trimmed and in lowercase, without duplicates.

### Example requests

Create a tutor profile:

```bash
curl -X POST http://localhost:8080/api/profiles \
  -H "Content-Type: application/json" \
  -d '{
        "name": "Asha Rao",
        "email": "asha@example.test",
        "bio": "Teaches Java to beginners",
        "subjectTags": ["java"]
      }'
```

Response (`201 Created`):

```json
{
  "id": 1,
  "name": "Asha Rao",
  "email": "asha@example.test",
  "bio": "Teaches Java to beginners",
  "subjectTags": ["java"]
}
```

Create a tutoring offer for that tutor (`ownerId` is the profile id):

```bash
curl -X POST http://localhost:8080/api/listings \
  -H "Content-Type: application/json" \
  -d '{
        "title": "Java collections practice",
        "description": "Beginner exercises on lists and maps",
        "topicTags": ["collections"],
        "ownerId": 1
      }'
```

Response (`201 Created`):

```json
{
  "id": 1,
  "title": "Java collections practice",
  "description": "Beginner exercises on lists and maps",
  "topicTags": ["collections"],
  "ownerId": 1
}
```

Find records by tag, and list a tutor's offers:

```bash
curl "http://localhost:8080/api/profiles/search?tag=java"
curl "http://localhost:8080/api/listings/search?tag=collections"
curl "http://localhost:8080/api/listings/by-owner/1"
```

Update only one field with PATCH:

```bash
curl -X PATCH http://localhost:8080/api/profiles/1 \
  -H "Content-Type: application/json" \
  -d '{"bio": "Teaches Java to beginners and intermediates"}'
```

A Postman collection covering every endpoint, including the error cases,
is in `postman/peer-tutoring-exchange.postman_collection.json`. Import it
and run the requests in order; creating the profile and the offer saves
their ids into collection variables for the later requests.

## DTO decisions

- Each resource has separate `CreateRequest`, `ReplaceRequest`,
  `PatchRequest` and `Response` DTOs, so the API contract for every
  operation is explicit and entities are never exposed directly.
- Create and replace requests require every editable field. Names and
  titles must not be blank, the contact email must be a valid email
  address, and tag lists must contain at least one non-blank tag. An
  offer's `ownerId` is required and must belong to an existing profile.
- Response DTOs contain the generated `id` plus all stored fields. An
  offer response carries `ownerId` instead of nesting the whole profile,
  which keeps responses small and avoids circular JSON.
- PUT replaces the full editable state. The generated id never changes,
  and an offer may be moved to a different existing owner.
- PATCH changes only the fields that are supplied. A field that is left
  out of the JSON, or sent explicitly as `null`, keeps its current value.
  A supplied blank string, an empty tag list, or an invalid email is
  rejected with `400`. For example, patching only `bio` preserves the
  name, email and subject tags.
- Contact emails are unique across tutor profiles, compared without
  regard to letter case. Creating, replacing or patching a profile with
  another tutor's email returns `409`.

## Verification

Integration tests (`TutorProfileApiTest`, `TutoringOfferApiTest`) run the
full HTTP layer against an in-memory database and cover the handbook
checklist:

- create, list, retrieve, replace, patch and search for both modules,
  including the handbook sample (Asha Rao and her Java collections offer)
- patching one field preserves the rest; explicit `null` leaves a field
  unchanged; a supplied blank value is rejected
- mixed-case tag search, and an empty array when nothing matches
- invalid input returns `400`, a missing record returns `404`, a duplicate
  email returns `409`
- creating an offer for an unknown owner returns `404`; listing offers by
  an existing owner works, and by an unknown owner returns `404`

Latest run: **16 tests, 0 failures, 0 errors, 0 skipped**
(`TutorProfileApiTest`: 8 tests, `TutoringOfferApiTest`: 8 tests),
`BUILD SUCCESS`.
