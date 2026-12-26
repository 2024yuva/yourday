from fastapi import APIRouter
from pydantic import BaseModel
from typing import List, Optional
from starlette.concurrency import run_in_threadpool
from app.integrations.sarvam.client import sarvam_client
from app.integrations.supabase.client import supabase_store

router = APIRouter(prefix="/api/agent", tags=["agent"])


class TaskItem(BaseModel):
    id: Optional[str] = None
    title: str
    estimated_minutes: int
    completed: bool = False


class CalendarProposalItem(BaseModel):
    id: Optional[str] = None
    event_title: str
    proposed_time: Optional[str] = None
    status: str = "pending"


class AgentMessageRequest(BaseModel):
    message: str
    user_email: Optional[str] = "developer@yourday.app"
    persist: bool = True
    language_code: str = "en-IN"
    user_name: Optional[str] = None


class AgentMessageResponse(BaseModel):
    reply: str
    intent: str
    tasks: List[TaskItem]
    first_action: str
    calendar_proposals: List[CalendarProposalItem] = []
    persisted: bool = False


@router.post("/message", response_model=AgentMessageResponse)
async def handle_agent_message(req: AgentMessageRequest):
    plan = await run_in_threadpool(
        sarvam_client.generate_structured_plan,
        req.message,
        req.language_code,
        req.user_name,
    )

    tasks_out = [TaskItem(**t) for t in plan["tasks"]]
    proposals_out = [CalendarProposalItem(**p) for p in plan["calendar_proposals"]]
    persisted = False

    if req.persist and supabase_store.is_configured:
        try:
            user_id = await run_in_threadpool(
                supabase_store.ensure_user, req.user_email or "developer@yourday.app"
            )
            saved_tasks = await run_in_threadpool(
                supabase_store.create_tasks, plan["tasks"], user_id
            )
            if saved_tasks:
                tasks_out = [
                    TaskItem(
                        id=row.get("id"),
                        title=row["title"],
                        estimated_minutes=row.get("estimated_minutes", 15),
                        completed=row.get("completed", False),
                    )
                    for row in saved_tasks
                ]
                persisted = True

            saved_proposals: List[CalendarProposalItem] = []
            for p in plan["calendar_proposals"]:
                row = await run_in_threadpool(
                    supabase_store.create_proposal,
                    p["event_title"],
                    p.get("proposed_time"),
                    user_id,
                )
                if row:
                    saved_proposals.append(
                        CalendarProposalItem(
                            id=row.get("id"),
                            event_title=row["event_title"],
                            proposed_time=row.get("proposed_time"),
                            status=row.get("status", "pending"),
                        )
                    )
            if saved_proposals:
                proposals_out = saved_proposals
        except Exception:
            # Keep the AI response usable even if DB persistence fails
            persisted = False

    return AgentMessageResponse(
        reply=plan["reply"],
        intent=plan["intent"],
        tasks=tasks_out,
        first_action=plan["first_action"],
        calendar_proposals=proposals_out,
        persisted=persisted,
    )
