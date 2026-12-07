#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://127.0.0.1:8000}"
EMAIL="smoke-$(date +%s)-$$@example.com"
PASSWORD="SmokePass123"

command -v curl >/dev/null 2>&1 || { printf 'FAIL curl is required\n' >&2; exit 1; }
command -v jq >/dev/null 2>&1 || { printf 'FAIL jq is required\n' >&2; exit 1; }

HTTP_STATUS=""
HTTP_BODY=""

request() {
    local method="$1"
    local path="$2"
    local payload="${3:-}"
    local access_token="${4:-}"
    local args=(--silent --show-error --write-out $'\n%{http_code}' --request "$method")
    if [[ -n "$payload" ]]; then
        args+=(--header 'Content-Type: application/json' --data "$payload")
    fi
    if [[ -n "$access_token" ]]; then
        args+=(--header "Authorization: Bearer $access_token")
    fi

    local response
    response="$(curl "${args[@]}" "$BASE_URL$path")"
    HTTP_STATUS="${response##*$'\n'}"
    HTTP_BODY="${response%$'\n'*}"
}

redacted_body() {
    jq -c '
        if (.data | type) == "object" then
            .data |= (
                if has("access_token") then .access_token = "[REDACTED]" else . end
                | if has("refresh_token") then .refresh_token = "[REDACTED]" else . end
            )
        else . end
    ' <<<"$HTTP_BODY" 2>/dev/null || printf '[invalid JSON]'
}

body_matches() {
    jq -e --arg email "$EMAIL" "$1" <<<"$HTTP_BODY" >/dev/null 2>&1
}

report_step() {
    local name="$1"
    local expected_status="$2"
    local filter="$3"
    local output
    output="$(redacted_body)"
    if [[ "$HTTP_STATUS" == "$expected_status" ]] && body_matches "$filter"; then
        printf 'PASS %s (HTTP %s): %s\n' "$name" "$HTTP_STATUS" "$output"
    else
        printf 'FAIL %s (expected HTTP %s, got HTTP %s): %s\n' \
            "$name" "$expected_status" "$HTTP_STATUS" "$output"
        exit 1
    fi
}

request POST /api/v1/auth/register \
    "$(jq -cn --arg email "$EMAIL" --arg password "$PASSWORD" \
        '{email: $email, password: $password, full_name: "Smoke Test"}')"
report_step 'register' 201 \
    '.success == true and .data.user.email == $email and .data.access_token != null and .data.refresh_token != null'

request POST /api/v1/auth/login \
    "$(jq -cn --arg email "$EMAIL" --arg password "$PASSWORD" \
        '{email: $email, password: $password}')"
report_step 'login' 200 \
    '.success == true and .data.user.email == $email and .data.access_token != null and .data.refresh_token != null'
ACCESS_TOKEN="$(jq -er '.data.access_token' <<<"$HTTP_BODY")"
OLD_REFRESH_TOKEN="$(jq -er '.data.refresh_token' <<<"$HTTP_BODY")"

request GET /api/v1/auth/me '' "$ACCESS_TOKEN"
report_step 'me' 200 '.success == true and .data.email == $email'

request POST /api/v1/auth/refresh \
    "$(jq -cn --arg refresh_token "$OLD_REFRESH_TOKEN" '{refresh_token: $refresh_token}')"
report_step 'refresh rotation' 200 \
    '.success == true and .data.refresh_token != null and .data.access_token != null'
NEW_REFRESH_TOKEN="$(jq -er '.data.refresh_token' <<<"$HTTP_BODY")"

request POST /api/v1/auth/logout '' "$ACCESS_TOKEN"
report_step 'logout all sessions' 200 '.success == true and .data.logged_out == true'

request POST /api/v1/auth/refresh \
    "$(jq -cn --arg refresh_token "$OLD_REFRESH_TOKEN" '{refresh_token: $refresh_token}')"
report_step 'old refresh token rejected' 401 \
    '.success == false and .error.code == "INVALID_TOKEN" and .error.details == null'

request POST /api/v1/auth/refresh \
    "$(jq -cn --arg refresh_token "$NEW_REFRESH_TOKEN" '{refresh_token: $refresh_token}')"
report_step 'logged-out refresh token rejected' 401 \
    '.success == false and .error.code == "INVALID_TOKEN" and .error.details == null'