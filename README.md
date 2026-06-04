# Library MS

Monolithic Spring Boot library management system with:

- `STUDENT` and `LIBRARIAN` roles
- JWT access tokens and refresh tokens
- OTP-based email verification for account activation
- Forgot-password OTP reset flow
- Profile update and password change endpoints
- PostgreSQL persistence
- Swagger/OpenAPI docs
- Scheduled reminder emails and in-app alerts for loans nearing the due date
- DTO-based request and response payloads

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Web
- Spring Security
- Spring Data JPA
- PostgreSQL
- Spring Mail
- SpringDoc OpenAPI

## Local Setup

### 1. Start infrastructure

Use Docker Compose:

```bash
docker compose up -d
```

This starts PostgreSQL on `localhost:5432`.

### 2. Configure the app

Copy `.env.example` to `.env` and fill in your SMTP credentials:

```bash
cp .env.example .env
```

Key settings in `.env`:

- `spring.datasource.url` — PostgreSQL JDBC URL
- `spring.mail.host` / `spring.mail.port` — SMTP server (defaults to Gmail on port 587)
- `spring.mail.username` / `spring.mail.password` — SMTP credentials (for Gmail, use an [App Password](https://support.google.com/accounts/answer/185833))
- `app.mail.from` — sender address shown in outgoing emails
- `app.mail.enabled` — set to `false` to log emails instead of sending them

The `.env` file is loaded automatically when you run the app from the project root.

### 3. Run the app

```bash
mvn spring-boot:run
```

Swagger UI:

- `http://localhost:8080/swagger-ui.html`

OpenAPI JSON:

- `http://localhost:8080/api-docs`

## Default Seed Data

The app seeds:

- Librarian: `librarian@libraryms.local` / `librarian123`
- Student: `student@libraryms.local` / `student123`
- A small starter book catalog

## Authentication Flow

### 1. Register

`POST /api/auth/register`

Creates a student account in an inactive state.

The server:

- stores the account with `enabled=false`
- generates a 6-digit OTP
- emails the OTP to the user

For librarian-created accounts, use:

`POST /api/auth/librarians/register`

That endpoint is restricted to authenticated librarians.

### 2. Verify OTP

`POST /api/auth/verify-otp`

When the OTP is correct and not expired:

- the account is activated
- the user gets an access token and refresh token
- the refresh token is stored in the database for revocation/rotation

### 3. Login

`POST /api/auth/login`

Returns a fresh access token and refresh token for active accounts.

### 4. Refresh

`POST /api/auth/refresh`

Accepts a refresh token and returns a new token pair.

### 5. Logout

`POST /api/auth/logout`

Revokes the refresh token.

### 6. Resend OTP

`POST /api/auth/resend-otp`

Generates a fresh OTP for an account that has not been verified yet.

### 7. Forgot Password

`POST /api/auth/forgot-password`

Sends a one-time password reset code to the user email.

### 8. Reset Password

`POST /api/auth/reset-password`

Validates the reset OTP and stores the new password.

## Book and Loan Flow

### Public read

- `GET /api/books?page=0&size=20&sort=title,asc`
- `GET /api/books/{id}`

List endpoints return a paginated envelope:

```json
{
  "content": [],
  "page": 0,
  "size": 20,
  "totalElements": 42,
  "totalPages": 3,
  "first": true,
  "last": false
}
```

### Librarian actions

- `POST /api/books`
- `PUT /api/books/{id}`
- `DELETE /api/books/{id}`
- `GET /api/librarian/loans?page=0&size=20`

### Student actions

- `POST /api/student/books/{bookId}/borrow`
- `POST /api/student/loans/{loanId}/return`
- `GET /api/student/me/loans?page=0&size=20`
- `GET /api/notifications?page=0&size=20`
- `POST /api/notifications/{id}/read`
- `PUT /api/me`
- `PUT /api/me/password`

## Email and Alerts

The app sends three kinds of emails:

1. OTP verification email when an account is created
2. Borrow confirmation email when a student checks out a book
3. Due-soon reminder email when a loan is within the reminder window

The reminder job runs daily at `08:00` server time and checks for loans that are approaching their due date.

The same events also create in-app notifications that can be fetched from `GET /api/notifications`.

## Account Updates

- `PUT /api/me` updates your profile name and email.
- If you change your email, the account is temporarily disabled until you verify the new email with a fresh OTP.
- `PUT /api/me/password` changes your password after confirming the current password.

## Package Layout

The source uses the following package groups:

- `com.libraryms.controllers` for REST controllers and global exception handling
- `com.libraryms.models` for entities
- `com.libraryms.enums` for enums
- `com.libraryms.exceptions` for custom exceptions

## Security Notes

- Access tokens are JWTs and are sent in the `Authorization: Bearer <token>` header.
- Refresh tokens are JWTs too, but they are persisted in the database so they can be revoked and rotated.
- The API is stateless and uses Spring Security filters for authentication.

## Quick Test With cURL

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"student@libraryms.local","password":"student123"}'
```

Take the returned access token and call a protected endpoint:

```bash
curl http://localhost:8080/api/me \
  -H "Authorization: Bearer <access-token>"
```
