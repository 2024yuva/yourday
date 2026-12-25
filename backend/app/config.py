import os
from pydantic_settings import BaseSettings

class Settings(BaseSettings):
    SARVAM_API_KEY: str = os.getenv("SARVAM_API_KEY", "dummy_key")
    SARVAM_MODEL: str = os.getenv("SARVAM_MODEL", "sarvam-105b")
    SUPABASE_URL: str = os.getenv("SUPABASE_URL", "")
    SUPABASE_KEY: str = os.getenv("SUPABASE_KEY", "")

    class Config:
        env_file = ".env"
        extra = "ignore"

settings = Settings()
