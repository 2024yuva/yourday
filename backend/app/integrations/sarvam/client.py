import requests
from app.config import settings

class SarvamClient:
    def __init__(self):
        self.api_key = settings.SARVAM_API_KEY
        self.model = settings.SARVAM_MODEL
        self.base_url = "https://api.sarvam.ai/v2/chat/completions" # or standard v2 endpoint

    def generate_response(self, message: str) -> str:
        # If sarvamai python package or direct REST API is used:
        # Let's implement robust fallback or direct request to Sarvam Chat Completions V2 API
        headers = {
            "api-subscription-key": self.api_key,
            "Content-Type": "application/json"
        }
        payload = {
            "model": self.model,
            "messages": [
                {
                    "role": "system",
                    "content": (
                        "You are Yourday, a helpful personal AI agent. "
                        "Help users overcome procrastination. "
                        "Understand their goals, break work into "
                        "manageable steps and suggest practical next actions. "
                        "Never claim an external action has been completed "
                        "unless the backend confirms it."
                    )
                },
                {
                    "role": "user",
                    "content": message
                }
            ],
            "max_tokens": 1200
        }
        try:
            response = requests.post(self.base_url, json=payload, headers=headers, timeout=30)
            if response.status_code == 200:
                data = response.json()
                return data.get("choices", [{}])[0].get("message", {}).get("content", "")
            else:
                # Fallback response for hackathon/testing if API key isn't active yet
                return f"Let's make this manageable. (Sarvam AI API status {response.status_code})"
        except Exception as e:
            return f"Let's break this down into actionable steps. (Error connecting to Sarvam: {str(e)})"

sarvam_client = SarvamClient()
