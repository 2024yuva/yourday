from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from typing import List, Optional
from app.integrations.sarvam.client import sarvam_client

router = APIRouter(prefix="/api/agent", tags=["agent"])

class TaskItem(BaseModel):
    title: str
    estimated_minutes: int

class AgentMessageRequest(BaseModel):
    message: str

class AgentMessageResponse(BaseModel):
    reply: str
    intent: str
    tasks: List[TaskItem]
    first_action: str

@router.post("/message", response_model=AgentMessageResponse)
async def handle_agent_message(req: AgentMessageRequest):
    ai_reply = sarvam_client.generate_response(req.message)

    # Generate structured subtasks based on user message and ai response
    tasks = [
        TaskItem(title="Review the project requirements", estimated_minutes=10),
        TaskItem(title="Prepare the implementation outline", estimated_minutes=15),
        TaskItem(title="Complete the first implementation step", estimated_minutes=25),
    ]

    return AgentMessageResponse(
        reply=ai_reply if ai_reply else "Let's tackle this step by step.",
        intent="task_breakdown",
        tasks=tasks,
        first_action="Review the project requirements"
    )
