from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from typing import List, Optional
from starlette.concurrency import run_in_threadpool
from app.integrations.supabase.client import supabase_store

router = APIRouter(prefix="/api/tasks", tags=["tasks"])


class TaskCreate(BaseModel):
    title: str
    estimated_minutes: int = 15
    due_date: Optional[str] = None
    user_email: Optional[str] = "developer@yourday.app"


class TaskUpdate(BaseModel):
    title: Optional[str] = None
    estimated_minutes: Optional[int] = None
    completed: Optional[bool] = None


class TaskOut(BaseModel):
    id: str
    title: str
    estimated_minutes: int
    completed: bool
    due_date: Optional[str] = None
    created_at: Optional[str] = None


def _require_db():
    if not supabase_store.is_configured:
        raise HTTPException(status_code=503, detail="Supabase is not configured")


@router.get("", response_model=List[TaskOut])
async def list_tasks(user_email: Optional[str] = None):
    _require_db()
    user_id = None
    if user_email:
        user_id = await run_in_threadpool(supabase_store.ensure_user, user_email)
    return await run_in_threadpool(supabase_store.list_tasks, user_id)


@router.post("", response_model=TaskOut, status_code=201)
async def create_task(body: TaskCreate):
    _require_db()
    user_id = await run_in_threadpool(
        supabase_store.ensure_user, body.user_email or "developer@yourday.app"
    )
    created = await run_in_threadpool(
        supabase_store.create_tasks,
        [{"title": body.title, "estimated_minutes": body.estimated_minutes, "due_date": body.due_date}],
        user_id,
    )
    if not created:
        raise HTTPException(status_code=500, detail="Failed to create task")
    return created[0]


@router.patch("/{task_id}", response_model=TaskOut)
async def update_task(task_id: str, body: TaskUpdate):
    _require_db()
    fields = body.model_dump(exclude_none=True)
    if not fields:
        raise HTTPException(status_code=400, detail="No fields provided to update")
    updated = await run_in_threadpool(supabase_store.update_task, task_id, fields)
    if not updated:
        raise HTTPException(status_code=404, detail="Task not found")
    return updated


@router.delete("/{task_id}", status_code=204)
async def delete_task(task_id: str):
    _require_db()
    deleted = await run_in_threadpool(supabase_store.delete_task, task_id)
    if not deleted:
        raise HTTPException(status_code=404, detail="Task not found")
