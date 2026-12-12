# Profile API Contract v1

Base path: `/api/v1/profile`

All profile routes require `Authorization: Bearer <access_token>`. The profile document is stored separately from the account document, with its `_id` equal to the owning user's `_id`. Registration creates both documents in one MongoDB transaction; account deletion removes the user, profile, and refresh tokens in one transaction.

`GET /api/v1/profile` returns the profile fields directly in the standard success envelope. It sets an `ETag` containing a SHA-256 hash of the serialized response. A matching `If-None-Match` header returns `304 Not Modified` with the same `ETag`.

`PATCH /api/v1/profile` accepts field-level changes without version or idempotency headers:

```json
{
  "set": {
    "bio": "Backend developer",
    "phone": null,
    "linkedinUrl": "https://linkedin.com/in/student"
  },
  "skills": {
    "add": ["Python"],
    "remove": ["Java"]
  }
}
```

Only keys present in `set` are changed; `null` clears nullable values. `fullName` cannot be null or blank. Unknown and server-owned fields are rejected with `422` details identifying the invalid fields. Text fields have explicit length limits, URL fields must be valid HTTP(S) URLs, and the final skills list is capped at 50 items. A patch is applied atomically to the profile document. Skills keep their order: removals are dropped, then additions not already present are appended in request order, without duplicates.

The profile response includes `id`, `email`, `fullName`, `bio`, `phone`, `linkedinUrl`, `githubUrl`, `portfolioUrl`, `skills`, `college`, `branch`, `yearOfStudy`, `degree`, `graduationYear`, `cgpa`, `targetRole`, and `updatedAt`. Resume upload and verification fields are intentionally not part of this contract. `/api/profile` is not mounted; the only profile API path is under `/api/v1`.

## Migration

The migration command is batched and idempotent. It copies legacy `users.full_name` and `users.metadata` values into `profiles`, validates them against the new limits, and verifies profile counts before optional cleanup. Invalid legacy profile data stops the migration without removing source fields.

Take a database backup and review the target database before running the migration. Start with a dry run:

```sh
python -m scripts.migrate_profiles --dry-run
```

Apply the profile copy only after reviewing the dry-run report:

```sh
python -m scripts.migrate_profiles
```

Removing `metadata`, `full_name`, `profile_version`, and `profile_update_operations` from user documents is a separate, explicit action. Only after the profile copy and count verification succeed, and after the owner has confirmed the backup, run:

```sh
python -m scripts.migrate_profiles --contract
```

`--dry-run --contract` reports the cleanup plan but does not write or remove data. The migration command must be pointed only at the intended local/test database during development; do not run it against a non-local database without the required owner approval and backup.