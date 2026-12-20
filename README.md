# User Data API

Spring Boot API for the sign-up and sign-in UI in `first-my-app`.

## Docker

Build the image from this directory:

```powershell
docker build -t user-data:local .
```

Create a `.env` file next to the Dockerfile (do not commit it) with your MySQL connection
and JWT secret:

```powershell
DATABASE_URL=jdbc:mysql://host.docker.internal:3306/user_data
DATABASE_USERNAME=your_mysql_user
DATABASE_PASSWORD=your_mysql_password
JWT_SECRET_BASE64=your_base64_encoded_random_secret
CORS_ALLOWED_ORIGINS=http://localhost:5173
```

Generate a Base64 JWT secret that decodes to at least 32 random bytes in PowerShell:

```powershell
$bytes = [byte[]]::new(32)
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
[Convert]::ToBase64String($bytes)
```

Set `DATABASE_URL` to a MySQL server reachable from the container. `host.docker.internal`
works when MySQL runs on the Docker host; when using a separate database container, use
its Compose service name instead. The database (default schema `user_data`) must already
exist.

Run the API on port 8080:

```powershell
docker run --rm --env-file .env -p 8080:8080 user-data:local
```

The image runs as a non-root user. Keep `.env` and the JWT secret out of source control;
in production, inject these values through your platform's secret manager. The Java
persistence code uses Spring Data JPA; H2 is used only for automated tests. Tokens expire
after one hour by default; override this with `JWT_EXPIRATION` using an ISO-8601 duration
such as `PT30M`.

By default, the UI at `http://localhost:5173` is allowed to call the API. Set
`CORS_ALLOWED_ORIGINS` to a comma-separated list when deploying from other origins.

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
