# AI Mock Interview

An AI-powered mock interview platform for technical, resume-based, voice, camera, and coding practice, with answer feedback, ATS-style resume analysis, and progress tracking.

The main application is a React frontend and Node.js/Express API backed by PostgreSQL. A separate Java 17/Spring Boot API is included as a portfolio service; it is not connected to the React app or the Express API.

## Features

- Create interview sessions and practice technical questions.
- Get AI-generated questions and answer evaluations.
- Upload a resume to build a tailored interview or run an ATS-style scan.
- Practice with voice and camera interview experiences.
- Work through coding interview questions in an embedded editor.
- Review interview history, results, and leaderboard data.
- Sign in and register accounts; admin pages are role-protected.

## Technology

- **Frontend:** React, Vite, React Router, Tailwind CSS
- **Backend:** Node.js, Express, PostgreSQL; standalone Java 17/Spring Boot service
- **Database:** PostgreSQL
- **AI providers:** OpenRouter, Gemini, and DeepSeek
- **Testing and CI:** Jest, JUnit 5, GitHub Actions
- **Deployment:** Docker image and Render Blueprint configuration for the Java API; no live deployment is currently configured

## Requirements

- Node.js compatible with Vite 8 (Node.js `20.19+` or `22.12+`)
- npm
- PostgreSQL with a compatible application schema
- An API key for at least one supported AI provider for AI features

> **Database note:** This repository does not currently include database migrations or a schema setup script. Create/configure a PostgreSQL database with the schema expected by the application before using database-backed features.

## Getting started

Clone the repository and install dependencies in each app directory:

```bash
git clone https://github.com/officialindranildahivele/AI-Mock-Interview.git
cd AI-Mock-Interview

cd backend
npm ci
cp .env.example .env
mkdir -p uploads
```

Edit `backend/.env` with your PostgreSQL connection details and AI provider key(s). Do not commit this file or put API keys in the frontend.

In one terminal, start the API:

```bash
cd backend
npm run dev
```

In another terminal, start the frontend:

```bash
cd backend/frontend
npm ci
npm run dev
```

Open the frontend URL printed by Vite (by default, [http://localhost:5173](http://localhost:5173)). The API listens on port `8000` by default; its status endpoint is [http://localhost:8000/api/status](http://localhost:8000/api/status).

## Environment configuration

Configure these values in `backend/.env`:

| Variable | Purpose |
| --- | --- |
| `PORT` | Backend port; defaults to `8000` when unset. |
| `DB_USER` | PostgreSQL user. |
| `DB_HOST` | PostgreSQL host. |
| `DB_NAME` | PostgreSQL database name. |
| `DB_PASSWORD` | PostgreSQL password. |
| `DB_PORT` | PostgreSQL port; usually `5432`. |
| `JWT_SECRET` | Secret used to sign authentication tokens. Use a long, unique random value. |
| `ADMIN_EMAILS` | Optional comma-separated email allowlist for administrator access. |
| `OPENROUTER_API_KEY` | Optional OpenRouter API key. |
| `GEMINI_API_KEY` | Optional Google Gemini API key. |
| `DEEPSEEK_API_KEY` | Optional DeepSeek API key. |
| `OPENAI_API_KEY` | Optional OpenAI key for voice transcription. |
| `AI_PROVIDER` | Optional text-generation provider: `auto`, `openrouter`, `gemini`, or `deepseek`. |
| `TRANSCRIPTION_PROVIDER` | Optional voice transcription provider: `auto`, `openai`, `gemini`, or `openrouter`. |

At least one supported text-generation provider key is needed for AI-powered interview features. With `AI_PROVIDER=auto`, the backend tries configured providers. Provider-specific model overrides and purpose-specific provider selection are supported in `backend/services/aiProvider.js`. Voice transcription has its own provider selection and may use OpenAI, Gemini, or OpenRouter credentials.

The frontend currently targets `http://localhost:8000/api` directly. If you change the API host or port, update the API base URL in `backend/frontend/src/services/api.js` as well. The coding feature can run code locally during development, be configured to use Docker, or be disabled; review `CODE_RUNNER_MODE` handling in `backend/controllers/codingController.js` before exposing code execution to users.

## Useful commands

Run these from the relevant directory:

| Directory | Command | Description |
| --- | --- | --- |
| `backend` | `npm run dev` | Start the API with automatic restarts. |
| `backend` | `npm start` | Start the API normally. |
| `backend` | `npm test` | Run backend unit tests. |
| `backend/frontend` | `npm run dev` | Start the Vite development server. |
| `backend/frontend` | `npm run build` | Create a production frontend build. |
| `backend/frontend` | `npm run preview` | Preview the production frontend build. |
| `backend/frontend` | `npm run lint` | Run ESLint. |

## Standalone Java interview API

The Java service is a portfolio microservice alongside the existing Node.js application; the React frontend still uses the Express API. It manages interview-session metadata in memory, so sessions are cleared when the service restarts. Do not send personal or sensitive information to this demo service.

Requirements: Java 17 and Maven 3.6.3 or later.

```bash
cd services/interview-api
mvn test
mvn spring-boot:run
```

The service defaults to port `8080` and respects the `PORT` environment variable. It exposes `GET /actuator/health`, `POST /api/v1/interviews` with `{"role":"Backend Engineer"}`, `GET /api/v1/interviews` to list sessions, and `GET /api/v1/interviews/{id}`.

The root `render.yaml` defines a Docker-based Render web service using the free plan. To deploy, connect this GitHub repository to Render and create a Blueprint from `render.yaml`; Render will build the Java service's Dockerfile. The free instance may spin down, and the in-memory session store is not persistent. No live Render service has been provisioned by this repository change.

## Project planning files

- `planning/jira-backlog.csv` is a Jira CSV-import starter backlog. Import it into a Jira project and map the issue fields to your project workflow.
- `planning/interview-api-sprint-tracker.xlsx` tracks the same work with status validation, formulas, and a summary chart. Update it as you complete and review the sprint.

These are planning templates, not evidence of prior professional Jira or Scrum experience.

## Project layout

```text
backend/
├── config/       # Database connection
├── controllers/  # API request handlers
├── middleware/   # Authentication and authorization
├── routes/       # Express API routes
├── services/     # AI, resume, transcription, and reporting logic
├── uploads/      # Local uploaded resumes (not tracked by Git)
└── frontend/     # React + Vite application
services/
└── interview-api/ # Standalone Java/Spring Boot REST API
planning/          # Jira import backlog and Excel sprint tracker
```

## Security and privacy

- Keep `backend/.env` private. The root `.gitignore` excludes environment files, dependencies, and uploaded files.
- Never publish API keys, database passwords, JWT secrets, or real user resumes.
- Resume uploads are stored locally in `backend/uploads/`; review your retention and access requirements before deploying.
- Voice and camera features may require browser permission and a secure context when deployed.

## Current limitations

- The frontend API URL is configured in source rather than through a Vite environment variable.
- Database schema creation and migrations are not included in this repository.
- The main React/Express application is not deployed; the Render Blueprint covers only the standalone Java API.
