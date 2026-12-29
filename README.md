# CEMS

CEMS is the backend of a money transfer app for a currency exchange office.
Users register, wait for an admin to approve them, get an account, and send money to each other by alias.

## Tech stack

| Area | Used |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.5 |
| Build | Maven (wrapper included) |
| Database | H2 (file), Spring Data JPA |
| Security | Spring Security, JWT (jjwt), BCrypt |
| Validation | Jakarta Bean Validation |
| Live updates | Server-Sent Events (SSE) |
| API docs | springdoc OpenAPI (Swagger UI) |
| Tests | JUnit 5, Mockito |

## Main features

- **Registration and login:** a new user is `PENDING_VERIFICATION` and cannot log in until an admin approves them. Login returns a JWT that is valid for 30 minutes.
- **Status check on every request:** a user who gets disabled is blocked immediately, even with a valid token.
- **Admin:** list, search and filter users, and approve or disable them. The first admin is created on startup.
- **Accounts:** approving a user creates their account automatically, in JOD, with a starting balance of 500. The user can then choose an alias.
- **Transfers:** send money to another active user by alias. Each transfer is saved as a record.
- **Live balance:** the sender and the receiver are notified as soon as a transfer is committed.

## How transfers stay correct

- Each transfer runs in one transaction, so both balances change or neither does.
- Both accounts are locked with a pessimistic write lock before their balances are read.
- Locks are always taken in the same order, so two opposite transfers cannot deadlock each other.
- The sender comes from the token, never from the request body.

## API

| Method | Path | Access | Purpose |
|---|---|---|---|
| POST | `/auth/users` | Public | Register |
| POST | `/auth/users/login` | Public | Log in and get a token |
| GET | `/api/users` | Signed in | Read own profile |
| PATCH | `/api/users` | Signed in | Update own profile |
| PATCH | `/api/users/alias` | Signed in | Set or change own account alias |
| GET | `/api/accounts/me` | Signed in | Read own account and balance |
| GET | `/api/accounts/me/stream` | Signed in | Balance change events (SSE) |
| POST | `/api/transfers` | Signed in | Send money |
| GET | `/api/admins` | Admin | List users (paging, sorting, search, status filter) |
| PATCH | `/api/admins/{id}/status` | Admin | Approve or disable a user |

Protected endpoints need the header `Authorization: Bearer <token>`.

## Running locally

You need JDK 17 or later.

1. Create a file named `secrets.properties` next to `pom.xml`. Git ignores it, so never commit real values.

   ```properties
   # At least 32 characters
   app.jwt.secret=<long-random-secret>

   # First admin. Leave the email or password empty to skip creating it.
   app.admin.name=<name>
   app.admin.phone=<phone>
   app.admin.email=<email>
   app.admin.password=<password>
   ```

2. Start the application:

   ```bash
   ./mvnw spring-boot:run
   ```

   On Windows, use `mvnw.cmd spring-boot:run`.

3. Open Swagger UI at <http://localhost:8080/swagger-ui.html>.

The database is stored in `./data` and is created on the first run.

> The H2 console (`/h2-console`) is open for local development. Disable it before any deployment.

## Tests

```bash
./mvnw test -Dtest=AccountTransferServiceTest
```

These unit tests cover the transfer rules.

## Project structure

Base package: `com.cems.server`

| Package | Contains |
|---|---|
| `controller` | REST endpoints, kept thin |
| `usecase` | Business logic, one service per use case with a single `execute` method |
| `model` | JPA entities and DTOs |
| `repository` | Spring Data repositories |
| `security` | JWT filter, token handling, user status check |
| `listener` | Reactions to events after a commit |
| `exception` | Exceptions and one global error handler |
| `config` | Security, CORS, OpenAPI, admin seeding |
| `common` | Shared enums and helpers |
