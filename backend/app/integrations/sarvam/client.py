import json
import re
from typing import Any, Dict, List, Optional
import requests
from sarvamai import SarvamAI
from app.config import settings

LANGUAGE_NAMES = {
    "en-IN": "English",
    "hi-IN": "Hindi (हिन्दी)",
    "ta-IN": "Tamil (தமிழ்)",
    "te-IN": "Telugu (తెలుగు)",
    "kn-IN": "Kannada (ಕನ್ನಡ)",
    "ml-IN": "Malayalam (മലയാളം)",
}

DEFAULT_SPEAKER_BY_LANG = {
    "en-IN": "priya",
    "hi-IN": "priya",
    "ta-IN": "priya",
    "te-IN": "priya",
    "kn-IN": "priya",
    "ml-IN": "priya",
}

STRUCTURED_SYSTEM_PROMPT = (
    "You are Yourday, a helpful personal AI agent that helps users overcome procrastination. "
    "Understand their goals, break work into small, concrete, manageable steps, and suggest practical next actions. "
    "Never claim an external action (like creating a calendar event) has been completed.\n\n"
    "Respond ONLY with valid JSON matching this schema:\n"
    "{\n"
    '  "reply": "Short encouraging coaching message (2-4 sentences)",\n'
    '  "intent": "task_breakdown" | "daily_planning" | "focus_support",\n'
    '  "tasks": [\n'
    '    {"title": "Concrete action step", "estimated_minutes": 10}\n'
    "  ],\n"
    '  "first_action": "The single smallest 5-minute starter step",\n'
    '  "calendar_proposals": [\n'
    '    {"event_title": "Optional focus block title", "proposed_time": "ISO-8601 timestamp or null"}\n'
    "  ]\n"
    "}\n"
    "Include 2 to 5 tasks. Only include calendar_proposals if scheduling a time block makes sense, otherwise use []."
)


def _extract_json(raw_text: str) -> Dict[str, Any]:
    """Parse JSON from model output, stripping optional markdown code fences."""
    cleaned = raw_text.strip()
    fence_match = re.search(r"```(?:json)?\s*(\{.*?\})\s*```", cleaned, re.DOTALL)
    if fence_match:
        cleaned = fence_match.group(1)
    else:
        brace_match = re.search(r"\{.*\}", cleaned, re.DOTALL)
        if brace_match:
            cleaned = brace_match.group(0)
    return json.loads(cleaned)


class SarvamClient:
    def __init__(self):
        self.api_key = settings.SARVAM_API_KEY
        self.model = settings.SARVAM_MODEL
        self.base_url = "https://api.sarvam.ai/v2/chat/completions"

    def _chat(self, messages: List[Dict[str, str]], max_tokens: int = 3000) -> str:
        headers = {
            "api-subscription-key": self.api_key,
            "Content-Type": "application/json",
        }
        payload = {
            "model": self.model,
            "messages": messages,
            "max_tokens": max_tokens,
        }
        response = requests.post(self.base_url, json=payload, headers=headers, timeout=30)
        if response.status_code == 200:
            data = response.json()
            message = data.get("choices", [{}])[0].get("message", {})
            return (message.get("content") or "").strip()
        raise RuntimeError(f"Sarvam AI API status {response.status_code}")

    def generate_response(self, message: str) -> str:
        try:
            return self._chat([
                {
                    "role": "system",
                    "content": (
                        "You are Yourday, a helpful personal AI agent. "
                        "Help users overcome procrastination. "
                        "Understand their goals, break work into "
                        "manageable steps and suggest practical next actions. "
                        "Never claim an external action has been completed "
                        "unless the backend confirms it."
                    ),
                },
                {"role": "user", "content": message},
            ])
        except Exception as e:
            return f"Let's break this down into actionable steps. (Error connecting to Sarvam: {str(e)})"

    def generate_structured_plan(
        self,
        message: str,
        language_code: str = "en-IN",
        user_name: Optional[str] = None,
    ) -> Dict[str, Any]:
        default_tasks = [
            {"title": "Define the smallest 5-minute starter step", "estimated_minutes": 5},
            {"title": "Draft a quick outline of what needs to be done", "estimated_minutes": 15},
            {"title": "Complete the first focused work block", "estimated_minutes": 25},
        ]
        lang_label = LANGUAGE_NAMES.get(language_code, "English")
        name_hint = f"Address the user as {user_name}. " if user_name else ""
        lang_instruction = (
            f"IMPORTANT: Write 'reply', 'tasks[].title', 'first_action', and 'calendar_proposals[].event_title' "
            f"naturally in {lang_label} (locale {language_code}). {name_hint}"
        )
        try:
            raw = self._chat([
                {"role": "system", "content": f"{STRUCTURED_SYSTEM_PROMPT}\n\n{lang_instruction}"},
                {"role": "user", "content": message},
            ])
            parsed = _extract_json(raw)
            tasks = [
                {
                    "title": str(t.get("title", "")).strip(),
                    "estimated_minutes": max(1, int(t.get("estimated_minutes", 15))),
                }
                for t in parsed.get("tasks", [])
                if str(t.get("title", "")).strip()
            ]
            if not tasks:
                tasks = default_tasks
            proposals = [
                {
                    "event_title": str(p.get("event_title", "")).strip(),
                    "proposed_time": p.get("proposed_time") or None,
                }
                for p in parsed.get("calendar_proposals", [])
                if str(p.get("event_title", "")).strip()
            ]
            return {
                "reply": str(parsed.get("reply") or "Let's tackle this step by step."),
                "intent": str(parsed.get("intent") or "task_breakdown"),
                "tasks": tasks,
                "first_action": str(parsed.get("first_action") or tasks[0]["title"]),
                "calendar_proposals": proposals,
            }
        except Exception as e:
            fallback_reply = self.generate_response(message) if "json" in str(e).lower() else (
                f"Let's break this down into actionable steps. ({e})"
            )
            return {
                "reply": fallback_reply,
                "intent": "task_breakdown",
                "tasks": default_tasks,
                "first_action": default_tasks[0]["title"],
                "calendar_proposals": [],
            }

    def synthesize_speech(
        self,
        text: str,
        language_code: str = "en-IN",
        speaker: Optional[str] = None,
    ) -> str:
        """Convert text to base64 MP3 using Sarvam AI Bulbul v3."""
        client = SarvamAI(api_subscription_key=self.api_key)
        chosen_speaker = speaker or DEFAULT_SPEAKER_BY_LANG.get(language_code, "priya")
        res = client.text_to_speech.convert(
            text=text[:2500],
            language_code=language_code,
            speaker=chosen_speaker,
            model="bulbul:v3",
            output_audio_codec="mp3",
        )
        if not res.audios:
            raise RuntimeError("Sarvam TTS returned empty audio")
        return res.audios[0]


sarvam_client = SarvamClient()
