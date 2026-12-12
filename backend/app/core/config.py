import ipaddress
from pathlib import Path
from typing import Any, Literal

from pydantic import Field, field_validator, model_validator
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    model_config = SettingsConfigDict(
        env_file=Path(__file__).resolve().parents[2] / ".env",
        env_file_encoding="utf-8",
        extra="ignore",
        enable_decoding=False,
    )

    MONGODB_URI: str
    DB_NAME: str = "skillpilot_androidDB"
    JWT_SECRET: str
    ENV: Literal["dev", "prod"] = "dev"
    JWT_ALGORITHM: Literal["HS256", "HS384", "HS512"] = "HS256"
    REDIS_URL: str | None = None
    TRUSTED_PROXY_IPS: list[str] = Field(default_factory=list)
    MONGO_MIN_POOL_SIZE: int = Field(default=0, ge=0)
    MONGO_MAX_POOL_SIZE: int = Field(default=100, gt=0)
    MONGO_MAX_IDLE_TIME_MS: int = Field(default=60_000, gt=0)
    MONGO_SERVER_SELECTION_TIMEOUT_MS: int = Field(default=5_000, gt=0)
    MONGO_CONNECT_TIMEOUT_MS: int = Field(default=5_000, gt=0)
    MONGO_SOCKET_TIMEOUT_MS: int = Field(default=15_000, gt=0)
    MONGO_WAIT_QUEUE_TIMEOUT_MS: int = Field(default=5_000, gt=0)
    ACCESS_TOKEN_MINUTES: int = Field(default=15, gt=0)
    REFRESH_TOKEN_DAYS: int = Field(default=7, gt=0)
    CORS_ORIGINS: list[str] = Field(default_factory=lambda: ["*"])
    LOGIN_RATE_LIMIT: int = Field(default=5, gt=0)
    LOGIN_RATE_LIMIT_PER_IP: int = Field(default=30, gt=0)
    LOGIN_RATE_WINDOW_SECONDS: int = Field(default=15 * 60, gt=0)
    REGISTER_RATE_LIMIT: int = Field(default=20, gt=0)
    REGISTER_RATE_LIMIT_PER_ACCOUNT: int = Field(default=5, gt=0)
    REGISTER_RATE_WINDOW_SECONDS: int = Field(default=60 * 60, gt=0)
    REFRESH_RATE_LIMIT: int = Field(default=30, gt=0)
    REFRESH_RATE_LIMIT_PER_ACCOUNT: int = Field(default=60, gt=0)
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

    @field_validator("TRUSTED_PROXY_IPS", mode="before")
    @classmethod
    def parse_trusted_proxy_ips(cls, value: Any) -> Any:
        if isinstance(value, str):
            value = [address.strip() for address in value.split(",") if address.strip()]
        if isinstance(value, list):
            try:
                for address in value:
                    ipaddress.ip_network(address, strict=False)
            except ValueError as error:
                raise ValueError("TRUSTED_PROXY_IPS must contain valid IP addresses or CIDRs") from error
        return value

    @model_validator(mode="after")
    def validate_security_settings(self) -> "Settings":
        if len(self.JWT_SECRET) < 32:
            raise ValueError("JWT_SECRET must be at least 32 characters long")
        if self.MONGO_MIN_POOL_SIZE > self.MONGO_MAX_POOL_SIZE:
            raise ValueError("MONGO_MIN_POOL_SIZE must not exceed MONGO_MAX_POOL_SIZE")
        if self.ENV == "prod":
            if not self.CORS_ORIGINS:
                raise ValueError("CORS_ORIGINS must be explicitly configured in prod")
            if "*" in self.CORS_ORIGINS:
                raise ValueError("CORS_ORIGINS must not contain '*' in prod")
            if not self.REDIS_URL:
                raise ValueError("REDIS_URL must be explicitly configured in prod")
        return self


settings = Settings()