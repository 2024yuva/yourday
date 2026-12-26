from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from typing import Optional
from starlette.concurrency import run_in_threadpool
from app.integrations.sarvam.client import sarvam_client

router = APIRouter(prefix="/api/voice", tags=["voice"])


class TtsRequest(BaseModel):
    text: str
    language_code: str = "en-IN"
    speaker: Optional[str] = None


class TtsResponse(BaseModel):
    audio_base64: str
    mime_type: str = "audio/mp3"
    language_code: str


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
