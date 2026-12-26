# Yourday

> **An agent that gets everyday tasks done for you.**
>
> Built for the **Sarvam AI Year-End Hackathon 2026** · Track: **Stop Procrastinating**

Yourday is an AI-powered personal assistant for students and young professionals. It helps turn overwhelming responsibilities into clear next steps, organise the day, and build momentum through small, achievable actions.

Instead of giving people yet another place to maintain a to-do list, Yourday is designed to help them move from *“I need to do this”* to *“I'm getting it done.”*

---

## Why I built Yourday

Procrastination isn't always about a lack of motivation. Sometimes there are too many things competing for attention. An assignment is due, an email needs a reply, a project is falling behind, and the hardest part is simply deciding where to begin.

I wanted to explore a more useful kind of productivity app: one that does more than store tasks or send reminders. Yourday brings an AI agent into the everyday workflow to help users understand what needs attention, break large tasks into manageable steps, plan a realistic next move, and follow through.

The idea is simple: **spend less time organising your work and more time making progress.**

Yourday is being built around the *Stop Procrastinating* track of the Sarvam AI Year-End Hackathon. Sarvam AI powers the agent experience, including conversational assistance and task breakdown.

## What Yourday does

Yourday combines an AI companion with practical tools for planning and follow-through.

- **AI companion:** Describe what's on your mind and get help deciding what to do next.
- **Task breakdown:** Turn an overwhelming task or deadline into smaller, actionable steps.
- **Daily planning:** See priorities and organise work into manageable chunks.
- **Focus mode:** Use a five-minute starter to overcome the friction of beginning, or start a longer focus session.
- **Task management:** Track tasks, estimated durations and completion.
- **Progress tracking:** See completed tasks, focus time and weekly momentum.
- **Action proposals:** Review suggested actions, such as calendar-related changes, before they are carried out.

Yourday is designed around an approval-first principle: users should stay in control of consequential actions. The app should clearly distinguish between a suggestion, an action awaiting approval and an action confirmed as completed.

## Android app

Yourday is being developed as a **native Android application** using Kotlin and Jetpack Compose.

| Screen | Purpose |
|---|---|
| **Home** | AI companion briefing, suggested next step and a prompt to ask Yourday for help. |
| **Tasks** | View and manage tasks, durations and completion. |
| **Focus** | Start a five-minute starter or a timed focus session. |
| **Calendar** | View the daily schedule and review event proposals. |
| **Progress** | Track weekly activity, completed tasks and focus time. |
| **Settings** | View app settings and integration status. |

## How it works

At a high level, the Android app sends a user's request to the FastAPI backend. The backend uses Sarvam AI to interpret the request and generate helpful guidance or a task breakdown. App data and supported workflows are handled by the backend and database layer.

```text
┌────────────────────────────┐
│     Yourday Android App    │
│  Kotlin · Jetpack Compose  │
└─────────────┬──────────────┘
              │ Retrofit API requests
              ▼
┌────────────────────────────┐
│       FastAPI Backend      │
│ API · Agent orchestration  │
└───────┬─────────────┬──────┘
        │             │
        ▼             ▼
┌──────────────┐  ┌────────────────┐
│  Sarvam AI   │  │    Supabase    │
│  sarvam-105b │  │  PostgreSQL    │
└──────────────┘  └────────────────┘
```

### Yourday app preview screenhots, demo video

# Opening
<img width="280" height="596" alt="image" src="https://github.com/user-attachments/assets/5f481f92-7985-4755-a34e-4c774c88e131" />

# HomeScreen
<img width="1080" height="2424" alt="image" src="https://github.com/user-attachments/assets/76ca5748-80a7-4f0e-b309-58b87c13d20e" />

# Language Selection
<img width="282" height="602" alt="image" src="https://github.com/user-attachments/assets/18dc24b3-d6fe-4b27-aa30-136779068e8d" />

# Focus Mode
<img width="289" height="600" alt="image" src="https://github.com/user-attachments/assets/7affe6e9-ffcb-4b25-9426-8a3d8938494f" />

# AI Agent
<img width="294" height="606" alt="image" src="https://github.com/user-attachments/assets/3bfeb38d-8dc6-4246-991c-b7204f4c700e" />
<img width="295" height="606" alt="image" src="https://github.com/user-attachments/assets/61d97019-878a-486e-8943-2c56017fe830" />
<img width="294" height="611" alt="image" src="https://github.com/user-attachments/assets/8250b84b-ddb6-4efd-8ba6-797c9d0f9078" />
[approval pending]<img width="291" height="607" alt="image" src="https://github.com/user-attachments/assets/1bb78d72-6a67-4d9c-b184-c8ebe16426bd" />


# Task section
<img width="295" height="599" alt="image" src="https://github.com/user-attachments/assets/997830b8-b62c-4669-9b07-ffa5c3c1111f" />


# Demo video
[Watch the video](https://drive.google.com/file/d/1WkEWg0pWIU1XUjx2Bhoj4EJWA6mlqRnF/view?usp=sharing)

### Technology stack

| Layer | Technology |
|---|---|
| Android | Kotlin, Android Studio, Jetpack Compose, Material 3 |
| App architecture | MVVM |
| Networking | Retrofit |
| Backend | Python, FastAPI |
| AI | Sarvam AI — `sarvam-105b` |
| Database | Supabase PostgreSQL |
| Database schema | SQL migrations |

## Project structure

```text
yourday/
├── android/                  # Native Android application
│   └── app/
├── backend/                  # FastAPI backend and Sarvam integration
│   └── app/
│       ├── api/
│       ├── integrations/
│       └── ...
├── supabase/
│   └── migrations/           # Database migrations
├── docs/                     # Documentation and project assets
├── README.md
└── .gitignore
```

The exact package and module structure may evolve as the project develops.

## Run locally

The following steps describe the local development setup. Adjust environment variable names or module paths if your local configuration uses different names.

### 1. Clone the repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd yourday
```

### 2. Configure the backend

Create a virtual environment and install the backend dependencies:

```bash
cd backend
python -m venv .venv
```

Activate it:

```bash
# Windows PowerShell
.venv\Scripts\Activate.ps1

# macOS / Linux
source .venv/bin/activate
```

Install dependencies:

```bash
pip install -r requirements.txt
```

Create a local `.env` file in the backend directory. Add the credentials required by your backend configuration, for example:

```env
SARVAM_API_KEY=your_sarvam_api_key
SARVAM_MODEL=sarvam-105b
SUPABASE_URL=your_supabase_project_url
SUPABASE_KEY=your_supabase_key
```

Use the variable names expected by `backend/app/config.py` if they differ from these examples. Keep `.env` out of version control.

Start the API from the backend directory (assuming the FastAPI application is exposed as `app.main:app`):

```bash
uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

Useful local endpoints:

- Health check: `http://localhost:8000/api/health`
- Interactive API docs: `http://localhost:8000/docs`

### 3. Configure Supabase

1. Create or select your Supabase project.
2. Open the SQL Editor in the Supabase dashboard.
3. Run the migration in `supabase/migrations/` (currently `20261225_initial_schema.sql`).
4. Add the Supabase credentials to the backend environment as required by the project configuration.

Do not commit database credentials or service-role keys. Keep privileged database access on the backend.

### 4. Run the Android app

1. Open the `android/` directory in Android Studio.
2. Allow Gradle to sync.
3. Start an Android emulator or connect a development device.
4. Run the `app` configuration.

For the Android **emulator**, the host machine's local FastAPI server is reachable at:

```text
http://10.0.2.2:8000
```

For a **physical Android device**, use your development computer's LAN IP address and ensure the phone and computer are on the same network. Development HTTP traffic may require a debug-only cleartext network configuration. Use HTTPS for deployed environments.

## Current MVP

The current implementation includes:

- A native Android app with six primary screens.
- A FastAPI health-check endpoint and agent messaging endpoint.
- A Sarvam AI client configured to use `sarvam-105b` for conversational assistance and task breakdown.
- Retrofit networking between Android and FastAPI.
- An initial Supabase schema for core app data, including users, tasks and calendar proposals.

The project is an active hackathon build. The depth and availability of individual integrations can change as implementation and testing continue. Calendar event proposals in the app should not be interpreted as proof that a live external calendar event has been created; external actions should only be reported as complete after the backend confirms execution.

## Roadmap

- [ ] Validate the full Android → FastAPI → Sarvam → Android request flow.
- [ ] Persist generated tasks and reflect updates consistently in the app.
- [ ] Strengthen task planning and prioritisation around deadlines and available time.
- [ ] Complete the approval and verification flow for supported external actions.
- [ ] Connect and test Google Calendar workflows.
- [ ] Add voice input and output with Sarvam speech products.
- [ ] Improve accessibility, error handling and offline/network states.
- [ ] Record an end-to-end demo of the Android app.

## Built for the Sarvam AI Year-End Hackathon

Yourday is a project built for the **Sarvam AI Year-End Hackathon 2026**, under the **Stop Procrastinating** track.

The hackathon is an opportunity to explore how Sarvam AI can power useful, action-oriented experiences. In Yourday, Sarvam is used as the intelligence layer that helps interpret a user's needs and turn them into manageable next steps.

## Security notes

- Never commit `.env` files, API keys, OAuth client secrets, signing keys or database credentials.
- Keep Sarvam and privileged Supabase credentials on the backend.
- Treat email, calendar content and other external data as untrusted input.
- Require explicit user approval before consequential external actions.
- Verify an action's result before displaying it as completed.

## Project status

Yourday is an evolving hackathon MVP. Features and integrations are being implemented and tested throughout the build sprint. Please refer to the running application and the latest repository commits for the most current implementation status.

---

**Yourday — less time stuck, more time getting things done.**
