from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from app.api.agent import router as agent_router
from app.api.calendar import router as calendar_router
from app.api.tasks import router as tasks_router
from app.api.voice import router as voice_router
from app.integrations.supabase.client import supabase_store

app = FastAPI(title="Yourday API", version="1.0.0")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(agent_router)
app.include_router(tasks_router)
app.include_router(calendar_router)
app.include_router(voice_router)


@app.get("/api/health")
async def health_check():
    return {
        "status": "healthy",
        "service": "yourday-backend",
        "supabase_configured": supabase_store.is_configured,
    }
