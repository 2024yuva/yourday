from typing import Any, Dict, List, Optional
from urllib.parse import urlparse
from supabase import Client, create_client
from app.config import settings


def _normalize_supabase_url(raw_url: str) -> str:
    parsed = urlparse(raw_url.strip())
    if parsed.scheme and parsed.netloc:
        return f"{parsed.scheme}://{parsed.netloc}"
    return raw_url.strip().rstrip("/")


class SupabaseStore:
    """Thin wrapper around the Supabase client for tasks and calendar proposals."""

    def __init__(self) -> None:
        self._client: Optional[Client] = None

    @property
    def client(self) -> Optional[Client]:
        if self._client is None and settings.SUPABASE_URL and settings.SUPABASE_KEY:
            self._client = create_client(_normalize_supabase_url(settings.SUPABASE_URL), settings.SUPABASE_KEY)
        return self._client

    @property
    def is_configured(self) -> bool:
        return bool(settings.SUPABASE_URL and settings.SUPABASE_KEY)

    def ensure_user(self, email: str = "developer@yourday.app") -> Optional[str]:
        """Return existing user id for email, creating the user if needed."""
        if not self.client:
            return None
        res = self.client.table("users").select("id").eq("email", email).limit(1).execute()
        if res.data:
            return res.data[0]["id"]
        created = self.client.table("users").insert({"email": email}).execute()
        return created.data[0]["id"] if created.data else None

    def list_tasks(self, user_id: Optional[str] = None) -> List[Dict[str, Any]]:
        if not self.client:
            return []
        query = self.client.table("tasks").select("*").order("created_at", desc=True)
        if user_id:
            query = query.eq("user_id", user_id)
        return query.execute().data or []

    def create_tasks(self, items: List[Dict[str, Any]], user_id: Optional[str] = None) -> List[Dict[str, Any]]:
        if not self.client or not items:
            return []
        rows = [
            {
                "title": item["title"],
                "estimated_minutes": item.get("estimated_minutes", 15),
                "completed": item.get("completed", False),
                **({"user_id": user_id} if user_id else {}),
                **({"due_date": item["due_date"]} if item.get("due_date") else {}),
            }
            for item in items
        ]
        return self.client.table("tasks").insert(rows).execute().data or []

    def update_task(self, task_id: str, fields: Dict[str, Any]) -> Optional[Dict[str, Any]]:
        if not self.client or not fields:
            return None
        res = self.client.table("tasks").update(fields).eq("id", task_id).execute()
        return res.data[0] if res.data else None

    def delete_task(self, task_id: str) -> bool:
        if not self.client:
            return False
        res = self.client.table("tasks").delete().eq("id", task_id).execute()
        return bool(res.data)

    def list_proposals(self, user_id: Optional[str] = None) -> List[Dict[str, Any]]:
        if not self.client:
            return []
        query = self.client.table("calendar_proposals").select("*").order("created_at", desc=True)
        if user_id:
            query = query.eq("user_id", user_id)
        return query.execute().data or []

    def create_proposal(self, event_title: str, proposed_time: Optional[str] = None, user_id: Optional[str] = None) -> Optional[Dict[str, Any]]:
        if not self.client:
            return None
        row: Dict[str, Any] = {
            "event_title": event_title,
            "status": "pending",
        }
        if proposed_time:
            row["proposed_time"] = proposed_time
        if user_id:
            row["user_id"] = user_id
        res = self.client.table("calendar_proposals").insert(row).execute()
        return res.data[0] if res.data else None

    def update_proposal_status(self, proposal_id: str, status: str) -> Optional[Dict[str, Any]]:
        if not self.client:
            return None
        res = self.client.table("calendar_proposals").update({"status": status}).eq("id", proposal_id).execute()
        return res.data[0] if res.data else None


supabase_store = SupabaseStore()
