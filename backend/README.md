# SkillPilot Backend

The backend is a FastAPI application using MongoDB. The root README's Spring Boot description is outdated; this `backend/` project is Python/FastAPI.

## Setup

Use Python 3.11 or newer. From `backend/`, create and activate a virtual environment and install the pinned dependencies:

```bash
python3.11 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
```

Copy `.env.example` to `.env` if `.env` does not already exist, then set the required values. Do not commit `.env`.

| Variable | Description |
| --- | --- |
| `MONGODB_URI` | Required MongoDB connection URI, for Atlas or a local `mongodb://` server. |
| `DB_NAME` | MongoDB database name; defaults to `skillpilot_androidDB`. |
| `JWT_SECRET` | Required secret used to sign authentication tokens; must be at least 32 characters. |
| `ENV` | Runtime environment, `dev` or `prod`; defaults to `dev`. Production disables `/docs` and `/openapi.json`. |
| `JWT_ALGORITHM` | JWT signing algorithm: `HS256`, `HS384`, or `HS512`; defaults to `HS256`. |
| `ACCESS_TOKEN_MINUTES` | Access-token lifetime in minutes; defaults to `15`. |
| `REFRESH_TOKEN_DAYS` | Refresh-token lifetime in days; defaults to `7`. |
| `CORS_ORIGINS` | Comma-separated allowed origins, or `*` for development. Defaults to `*`; production requires explicit origins and rejects `*`. |
| `LOGIN_RATE_LIMIT` / `LOGIN_RATE_WINDOW_SECONDS` | Login attempts per IP and email; default to `5` per `900` seconds. |
| `REGISTER_RATE_LIMIT` / `REGISTER_RATE_WINDOW_SECONDS` | Registrations per IP; default to `5` per `3600` seconds. |
| `REFRESH_RATE_LIMIT` / `REFRESH_RATE_WINDOW_SECONDS` | Refresh attempts per IP; default to `30` per `60` seconds. |

Rate limits are stored in memory per process; multiple application instances require a shared store such as Redis or MongoDB. The application pings MongoDB during startup and fails with a sanitized error if the connection is unavailable. It initializes its Beanie models and their declared indexes after a successful ping.

## Run

From `backend/`, with the virtual environment active and `.env` configured:

```bash
uvicorn app.main:app --host 0.0.0.0 --port 8001 --reload
```

The health endpoint is `http://localhost:8001/health`; interactive API documentation is at `http://localhost:8001/docs`.

For a physical phone on the same Wi-Fi, run `scripts/dev.sh` and use the printed LAN URL. If the phone cannot connect, confirm both devices share a network and allow incoming connections for the Python runtime in the macOS firewall settings.

## Test

```bash
pytest -q
```