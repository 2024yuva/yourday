from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from typing import List, Literal, Optional
from starlette.concurrency import run_in_threadpool
from app.integrations.supabase.client import supabase_store

router = APIRouter(prefix="/api/calendar", tags=["calendar"])


class ProposalCreate(BaseModel):
    event_title: str
    proposed_time: Optional[str] = None
    user_email: Optional[str] = "developer@yourday.app"


class ProposalStatusUpdate(BaseModel):
    status: Literal["pending", "approved", "rejected"]


class ProposalOut(BaseModel):
    id: str
    event_title: str
    proposed_time: Optional[str] = None
    status: str
    created_at: Optional[str] = None


def _require_db():
    if not supabase_store.is_configured:
        raise HTTPException(status_code=503, detail="Supabase is not configured")


@router.get("/proposals", response_model=List[ProposalOut])
async def list_proposals(user_email: Optional[str] = None):
    _require_db()
    user_id = None
    if user_email:
        user_id = await run_in_threadpool(supabase_store.ensure_user, user_email)
    return await run_in_threadpool(supabase_store.list_proposals, user_id)


@router.post("/proposals", response_model=ProposalOut, status_code=201)
async def create_proposal(body: ProposalCreate):
    _require_db()
    user_id = await run_in_threadpool(
        supabase_store.ensure_user, body.user_email or "developer@yourday.app"
    )
    created = await run_in_threadpool(
        supabase_store.create_proposal, body.event_title, body.proposed_time, user_id
    )
    if not created:
        raise HTTPException(status_code=500, detail="Failed to create calendar proposal")
    return created


@router.patch("/proposals/{proposal_id}", response_model=ProposalOut)
async def update_proposal(proposal_id: str, body: ProposalStatusUpdate):
    _require_db()
    updated = await run_in_threadpool(
        supabase_store.update_proposal_status, proposal_id, body.status
    )
    if not updated:
        raise HTTPException(status_code=404, detail="Calendar proposal not found")
    return updated
