from typing import Any, Literal

from pydantic import Field, field_validator, model_validator
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        extra="ignore",
        enable_decoding=False,
    )

    MONGODB_URI: str
    DB_NAME: str = "skillpilot_androidDB"
    JWT_SECRET: str
    ENV: Literal["dev", "prod"] = "dev"
    JWT_ALGORITHM: str = "HS256"
    ACCESS_TOKEN_MINUTES: int = 15
    REFRESH_TOKEN_DAYS: int = 7
    CORS_ORIGINS: list[str] = Field(default_factory=lambda: ["*"])
    LOGIN_RATE_LIMIT: int = Field(default=5, gt=0)
    LOGIN_RATE_WINDOW_SECONDS: int = Field(default=15 * 60, gt=0)
    REGISTER_RATE_LIMIT: int = Field(default=5, gt=0)
    REGISTER_RATE_WINDOW_SECONDS: int = Field(default=60 * 60, gt=0)
    REFRESH_RATE_LIMIT: int = Field(default=30, gt=0)
    REFRESH_RATE_WINDOW_SECONDS: int = Field(default=60, gt=0)

    @model_validator(mode="before")
    @classmethod
    def require_runtime_secrets(cls, values: Any) -> Any:
        if isinstance(values, dict):
            missing = [
                name
                for name in ("MONGODB_URI", "JWT_SECRET")
                if not str(values.get(name, "")).strip()
            ]
            if missing:
                joined = ", ".join(missing)
                raise ValueError(f"Set {joined} in backend/.env before starting the API")
        return values

    @field_validator("CORS_ORIGINS", mode="before")
    @classmethod
    def parse_cors_origins(cls, value: Any) -> Any:
        if isinstance(value, str):
            return [origin.strip() for origin in value.split(",") if origin.strip()]
        return value

    @model_validator(mode="after")
    def validate_security_settings(self) -> "Settings":
        if len(self.JWT_SECRET) < 32:
            raise ValueError("JWT_SECRET must be at least 32 characters long")
        if self.ENV == "prod":
            if not self.CORS_ORIGINS:
                raise ValueError("CORS_ORIGINS must be explicitly configured in prod")
            if "*" in self.CORS_ORIGINS:
                raise ValueError("CORS_ORIGINS must not contain '*' in prod")
        return self


settings = Settings()