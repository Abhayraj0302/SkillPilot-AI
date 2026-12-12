# Auth API Contract v1

Base path: `/api/v1/auth`

The auth endpoints are:

| Method | Path | Purpose |
| --- | --- | --- |
| `POST` | `/register` | Register a user and issue tokens. |
| `POST` | `/login` | Authenticate a user and issue tokens. |
| `POST` | `/refresh` | Rotate tokens using a refresh token. |
| `POST` | `/logout` | Revoke one session or all sessions for the authenticated user. |
| `GET` | `/me` | Return the authenticated user's profile. |
| `DELETE` | `/me` | Delete the authenticated user's account, profile, and sessions. |

`POST /register` accepts `email`, `password`, and `full_name`. `POST /login` accepts `email` and `password`. `POST /refresh` accepts `refresh_token`. Login passwords are limited to 256 characters and refresh tokens to 2048 characters; longer values return `422 VALIDATION_ERROR`. The `/me` and `/logout` endpoints require an `Authorization: Bearer <access_token>` header.

Registration writes the user, profile, and initial refresh token in one transaction. If a signup response is lost after the transaction commits, retrying `/register` with the same email and password issues a new token pair for that account; an existing email with a different password still returns `409 EMAIL_EXISTS`.

`POST /logout` accepts an optional JSON body of `{"refresh_token": "..."}`. When a refresh token is supplied, only that session is revoked and it must belong to the authenticated user. When the body or token is absent, all sessions for the authenticated user are revoked. The response data is `{"logged_out": true}`. Logging out of all sessions, and refresh-token reuse detection, also invalidate every access token issued to the user before that point; subsequent requests with those access tokens return `401 INVALID_TOKEN`. Logging out a single session revokes only its refresh token; the matching access token remains valid until it expires.

`DELETE /me` returns `{"deleted": true}`.

Access and refresh tokens must carry `sub`, `iat`, `exp`, and `jti` claims; tokens missing any of them are rejected with `401 INVALID_TOKEN`.

Successful responses use the `{"success": true, "message": null, "data": ...}` envelope. Token data contains `access_token`, `refresh_token`, `token_type`, `expires_in`, and `user`. The user data contains `id`, `email`, `full_name`, `role`, and `created_at`.

Errors use this envelope for every failure, including authentication, missing routes, unsupported methods, validation failures, and unexpected server errors. Auth operations document the 4xx responses `400`, `401`, `403`, `404`, `405`, `409`, `422`, and `429`:

```json
{
  "success": false,
  "error": {
    "code": "ERROR_CODE",
    "message": "Human-readable description",
    "details": null
  }
}
```

The token and user response field names are defined by `TokenResponse` and `UserResponse` and are unchanged by this contract alignment.