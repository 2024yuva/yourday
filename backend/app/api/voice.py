from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from typing import List, Optional
from starlette.concurrency import run_in_threadpool
from app.integrations.sarvam.client import sarvam_client

router = APIRouter(prefix="/api/voice", tags=["voice"])

SPEAKERS = [
    {"id": "priya", "name": "Priya", "style": "Warm & Natural"},
    {"id": "shubh", "name": "Shubh", "style": "Calm & Clear"},
    {"id": "kavya", "name": "Kavya", "style": "Friendly Companion"},
    {"id": "aditya", "name": "Aditya", "style": "Confident & Crisp"},
    {"id": "ishita", "name": "Ishita", "style": "Expressive"},
    {"id": "rohan", "name": "Rohan", "style": "Steady"},
]


class TtsRequest(BaseModel):
    text: str
    language_code: str = "en-IN"
    speaker: Optional[str] = None


class TtsResponse(BaseModel):
    audio_base64: str
    mime_type: str = "audio/mp3"
    language_code: str


class SttRequest(BaseModel):
    audio_base64: str
    language_code: str = "en-IN"
    audio_format: str = "wav"


class SttResponse(BaseModel):
    transcript: str
    language_code: str


@router.get("/speakers")
async def list_speakers():
    return {"speakers": SPEAKERS}


@router.post("/tts", response_model=TtsResponse)
async def text_to_speech(req: TtsRequest):
    if not req.text.strip():
        raise HTTPException(status_code=400, detail="Text must not be empty")
    try:
        audio_b64 = await run_in_threadpool(
            sarvam_client.synthesize_speech,
            req.text.strip(),
            req.language_code,
            req.speaker,
        )
        return TtsResponse(
            audio_base64=audio_b64,
            mime_type="audio/mp3",
            language_code=req.language_code,
        )
    except Exception as e:
        raise HTTPException(status_code=502, detail=f"Sarvam TTS error: {e}")


@router.post("/stt", response_model=SttResponse)
async def speech_to_text(req: SttRequest):
    if not req.audio_base64.strip():
        raise HTTPException(status_code=400, detail="Audio must not be empty")
    try:
        transcript = await run_in_threadpool(
            sarvam_client.transcribe_audio,
            req.audio_base64.strip(),
            req.language_code,
            req.audio_format,
        )
        return SttResponse(transcript=transcript, language_code=req.language_code)
    except Exception as e:
        raise HTTPException(status_code=502, detail=f"Sarvam STT error: {e}")
