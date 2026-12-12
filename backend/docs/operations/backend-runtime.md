# Backend Runtime Operations

## Production settings

MongoDB must be a replica set or sharded cluster; startup fails against a standalone server because registration and account deletion use transactions. Production requires `REDIS_URL`; rate-limit counters are shared by all API workers. Configure `MONGODB_URI`, `DB_NAME`, and `JWT_SECRET` as secrets and tune the `MONGO_*_POOL_SIZE` and `MONGO_*_TIMEOUT_MS` settings for the deployment. Defaults bound the Mongo connection pool at 100 connections and cap server selection, connection, socket, and wait-queue timeouts.

Set `TRUSTED_PROXY_IPS` to a comma-separated list of trusted proxy IPs or CIDRs. The API ignores `X-Forwarded-For` unless the direct peer is in that list, then walks the forwarded chain from the nearest proxy to the first untrusted client. The same resolved client IP is recorded in audit events. Do not add arbitrary client ranges to this setting.

Rate limits use expiring Redis counters. Defaults are 5 login attempts per account and 30 per IP per 15 minutes; registration allows 5 attempts per email and 20 per IP per hour; refresh allows 60 per token and 30 per IP per minute. Account keys are SHA-256 digests, not raw emails or tokens.

## Index deployment

Run the idempotent index creation command as a deployment step before starting production API workers:

```sh
python -m scripts.create_indexes
```

Production application startup skips automatic Beanie index creation. Development and tests continue to create model indexes at startup. The command prints only the selected database name and count of models; it never prints the connection string.

## Readiness and metrics

`GET /health/ready` pings MongoDB and Redis and returns `503` without connection details if either dependency is unavailable. `GET /metrics` returns request count, error count, requests per second, and p95/p99 latency for the last minute. Metrics use a bounded in-process sample buffer and contain no paths, account identifiers, IP addresses, emails, or user agents; scrape each worker separately when running multiple processes.