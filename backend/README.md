# SkillPilot Backend

The backend is a FastAPI application using MongoDB.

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
| `MONGODB_URI` | Required MongoDB connection URI for Atlas or a local server. The deployment must be a replica set or sharded cluster (see below). |
| `DB_NAME` | MongoDB database name; defaults to `skillpilot_androidDB`. |
| `JWT_SECRET` | Required secret used to sign authentication tokens; must be at least 32 characters. |
| `ENV` | Runtime environment, `dev` or `prod`; defaults to `dev`. Production disables `/docs` and `/openapi.json`. |
| `JWT_ALGORITHM` | JWT signing algorithm: `HS256`, `HS384`, or `HS512`; defaults to `HS256`. |
| `ACCESS_TOKEN_MINUTES` | Access-token lifetime in minutes; defaults to `15`. |
| `REFRESH_TOKEN_DAYS` | Refresh-token lifetime in days; defaults to `7`. |
| `CORS_ORIGINS` | Comma-separated allowed origins, or `*` for development. Defaults to `*`; production requires explicit origins and rejects `*`. |
| `LOGIN_RATE_LIMIT` / `LOGIN_RATE_WINDOW_SECONDS` | Login attempts per IP and email; default to `5` per `900` seconds. |
| `LOGIN_RATE_LIMIT_PER_IP` | Login attempts per IP in the login window; defaults to `30`. |
| `REGISTER_RATE_LIMIT` / `REGISTER_RATE_WINDOW_SECONDS` | Registrations per IP; default to `20` per `3600` seconds. |
| `REGISTER_RATE_LIMIT_PER_ACCOUNT` | Registrations per email in the registration window; defaults to `5`. |
| `REFRESH_RATE_LIMIT` / `REFRESH_RATE_WINDOW_SECONDS` | Refresh attempts per IP; default to `30` per `60` seconds. |
| `REFRESH_RATE_LIMIT_PER_ACCOUNT` | Refresh attempts per refresh token in the refresh window; defaults to `60`. |
| `REDIS_URL` | Redis URL for shared rate-limit counters. Optional in `dev` (an in-process store is used); required in `prod`. |
| `TRUSTED_PROXY_IPS` | Comma-separated proxy IPs/CIDRs whose `X-Forwarded-For` header is trusted for rate limiting and audit logs. Empty by default. |

`.env` is read from `backend/.env` regardless of the current working directory.

The application connects to MongoDB during startup and fails with a sanitized error if the connection is unavailable. Registration and account deletion use multi-document transactions, so startup also fails if the server is a standalone `mongod`. For local development, run a single-node replica set, for example:

```bash
docker run -d --name skillpilot-mongo -p 27017:27017 mongo:7 --replSet rs0
docker exec skillpilot-mongo mongosh --eval 'rs.initiate({_id: "rs0", members: [{_id: 0, host: "localhost:27017"}]})'
```

and set `MONGODB_URI=mongodb://localhost:27017/?directConnection=true`. The application initializes its Beanie models and their declared indexes after a successful connection.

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

Integration tests run against a real database named `skillpilot_test` (a replica set, as above):

```bash
RUN_INTEGRATION=1 DB_NAME=skillpilot_test MONGODB_URI='mongodb://localhost:27017/?directConnection=true' pytest -q tests/integration
```

With the API running on port 8001, `scripts/smoke_auth.sh` exercises the auth flow end to end (`BASE_URL` overrides the target).

## Scripts

Run maintenance scripts as modules from `backend/` so the `app` package is importable, for example `python -m scripts.create_indexes` or `python -m scripts.migrate_profiles --dry-run`.