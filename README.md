# User Data API

Spring Boot API for the sign-up and sign-in UI in `first-my-app`.

## Configuration

The API uses MySQL with Spring Data JPA. Create a database named `userdata` (for example,
with `CREATE DATABASE userdata;`). Configure `DATABASE_URL`, `DATABASE_USERNAME`, and
`DATABASE_PASSWORD` if your connection differs from the values in
`src/main/resources/application.yaml`. A typical local MySQL URL is
`jdbc:mysql://localhost:3306/userdata`.

The Java persistence code is database-agnostic; the H2 dependency is used only for
automated tests. For production, the MySQL JDBC driver configured in `pom.xml` is used.

Set `JWT_SECRET_BASE64` to a Base64-encoded random value of at least 32 bytes before
starting the application. For example, in PowerShell:

```powershell
$bytes = [byte[]]::new(32)
[Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$env:JWT_SECRET_BASE64 = [Convert]::ToBase64String($bytes)
.\mvnw.cmd spring-boot:run
```

By default, the UI at `http://localhost:5173` is allowed to call the API. Set
`CORS_ALLOWED_ORIGINS` to a comma-separated list when deploying from other origins.
Tokens expire after one hour by default; override this with `JWT_EXPIRATION` using an
ISO-8601 duration such as `PT30M`.

## Endpoints

All endpoints use the `/firstmyapp` prefix expected by the UI:

| Method | Path | Access | Request |
| --- | --- | --- | --- |
| `POST` | `/firstmyapp/auth/signup` | Public | `{"name":"Jane Doe","email":"jane@example.com","password":"secret123"}` |
| `POST` | `/firstmyapp/auth/signin` | Public | `{"email":"jane@example.com","password":"secret123"}` |
| `GET` | `/firstmyapp/auth/me` | Bearer JWT required | — |

Sign-up returns the created user details; sign-in returns `{"accessToken":"..."}`.
Send that token in `Authorization: Bearer <token>` to retrieve the current user.
Passwords are stored as BCrypt hashes and are never included in API responses.
