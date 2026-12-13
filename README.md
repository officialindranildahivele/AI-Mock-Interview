# AI Mock Interview

Practice technical, resume-based, voice, camera, and coding interviews with AI-generated questions and feedback. The platform also includes ATS-style resume analysis, interview history, and progress tracking.

The primary application is a React frontend and Node.js/Express API backed by PostgreSQL. The repository also includes a Java 17 Spring Boot REST API with Spring Data JPA and PostgreSQL for interview-session management.

## Live application

- Frontend: [AI Mock Interview](https://ai-mock-interview-web-eup6.onrender.com)
- Express API health: [api/status](https://ai-mock-interview-backend-5ute.onrender.com/api/status)

AI generation, answer feedback, and server-side voice transcription require provider credentials configured privately in Render. The deployed free PostgreSQL database is temporary and expires after 30 days.

## Features

- Register and sign in; access protected interview and account pages.
- Generate interview questions and receive AI feedback on answers.
- Upload a resume to create tailored interview practice or run an ATS-style scan.
- Practice with voice and camera interview flows.
- Solve coding questions in an embedded editor with selectable languages.
- Review interview history, results, leaderboard data, and admin overview.
- Use the Spring Boot REST API to create, retrieve, update, delete, and paginate interview-session metadata.

## Architecture and technology

| Area | Technologies |
| --- | --- |
| Frontend | React 19, Vite 8, React Router, Tailwind CSS, Monaco Editor, MediaPipe |
| Main API | Node.js, Express 5, PostgreSQL |
| Spring Boot REST API | Java 17, Spring Boot 4.2, Spring Data JPA, PostgreSQL, H2, Maven |
| AI providers | OpenRouter, Gemini, DeepSeek, and OpenAI for question generation and feedback; OpenAI also supports voice transcription |
| Tests and CI | Jest, JUnit 5, Mockito, GitHub Actions |
| Deployment config | Render Blueprint for the React/Express app, PostgreSQL, and Java API |

## Requirements

- Node.js `20.19+` or `22.12+` and npm for the React frontend.
- PostgreSQL (the API applies its schema migrations at startup).
- API credentials for the AI features you want to use.
- Java 17 and Maven 3.6.3+ only if running the Java API.
- Docker only if building an image or enabling Docker-based code execution.

> **Database note:** The Express API applies versioned SQL migrations at startup. The Render Blueprint uses a free PostgreSQL database for testing; Render states free databases expire after 30 days, so do not use it for durable or important data.

## Run locally

Clone the repository and install the backend dependencies:

```bash
git clone https://github.com/officialindranildahivele/AI-Mock-Interview.git
cd AI-Mock-Interview/backend
npm ci
cp .env.example .env
mkdir -p uploads
```

Set the database credentials and required provider keys in `backend/.env`. Keep secrets out of source control.

Start the API in one terminal:

```bash
cd backend
npm run dev
```

Start the frontend in a second terminal:

```bash
cd backend/frontend
npm ci
npm run dev
```

Open the Vite URL (usually [http://localhost:5173](http://localhost:5173)). The Express API defaults to port `8000`; check [http://localhost:8000/api/status](http://localhost:8000/api/status) for its health response.

## Configuration

The example file is [`backend/.env.example`](backend/.env.example). Configure values in `backend/.env`:

| Variable | Purpose |
| --- | --- |
| `PORT` | Express API port; defaults to `8000`. |
| `DB_USER`, `DB_HOST`, `DB_NAME`, `DB_PASSWORD`, `DB_PORT` | PostgreSQL connection settings. |
| `DATABASE_URL` | Optional PostgreSQL connection string; takes precedence over individual `DB_*` settings. |
| `JWT_SECRET` | Secret for signing authentication tokens; use a long, unique value. |
| `ADMIN_EMAILS` | Optional comma-separated administrator email allowlist. |
| `OPENROUTER_API_KEY`, `GEMINI_API_KEY`, `DEEPSEEK_API_KEY`, `OPENAI_API_KEY` | Credentials for text-generation features. OpenAI also supports voice transcription. |
| `AI_PROVIDER` | Optional provider preference: `auto`, `openrouter`, `gemini`, `deepseek`, or `openai`. Defaults to automatic selection. |
| `OPENAI_MODEL` | Optional OpenAI text model override; defaults to `gpt-4o-mini`. OpenAI API usage may incur charges. |
| `TRANSCRIPTION_PROVIDER` | Optional transcription provider: `auto`, `openai`, `gemini`, or `openrouter`. |
| `CODE_RUNNER_MODE` | Code execution mode: `local`, `docker`, or `disabled`. Defaults to `local` outside production and `disabled` in production. |

The AI provider service also accepts provider/model overrides, and transcription accepts optional endpoint/model overrides. See [`backend/services/aiProvider.js`](backend/services/aiProvider.js) and [`backend/services/transcribeAudio.js`](backend/services/transcribeAudio.js) for the supported names.

The frontend reads `VITE_API_BASE_URL` at build time and defaults to `http://localhost:8000/api` for local development. Render's `VITE_API_HOST` setting can be a service hostname with or without the `.onrender.com` suffix.

### API overview

The Express API is mounted under `/api`:

| Route prefix | Purpose |
| --- | --- |
| `/api/auth` | Registration and login |
| `/api/user` | Current profile and leaderboard |
| `/api/interview` | Create interviews, history, details, and results |
| `/api/answer` | Submit answers and transcribe voice answers |
| `/api/resume` | Resume upload and ATS scan |
| `/api/coding` | Run coding submissions |
| `/api/history`, `/api/result` | Interview history and results |
| `/api/admin` | Protected admin overview |
| `/api/status` | API status check |

Most application routes require authentication. The root route, `/api/status`, and the registration/login routes are public.

## Tests and useful commands

| Directory | Command | Purpose |
| --- | --- | --- |
| `backend` | `npm test` | Run Jest tests. |
| `backend` | `npm run dev` | Start Express with automatic restarts. |
| `backend` | `npm start` | Start Express normally. |
| `backend/frontend` | `npm run lint` | Run ESLint. |
| `backend/frontend` | `npm run build` | Build the frontend for production. |
| `backend/frontend` | `npm run preview` | Preview the production build. |
| repository root | `mvn -B -f services/interview-api/pom.xml verify` | Test and package the Java API. |

GitHub Actions runs the backend tests, frontend lint/build, Java tests, and Java Docker image build on pushes and pull requests.

## Spring Boot interview API

This service runs alongside the main app and does not replace the Express API:

```bash
cd services/interview-api
mvn spring-boot:run
```

It defaults to port `8080` and respects `PORT`. Endpoints include `GET /actuator/health`, `POST /api/v1/interviews` with `{"role":"Backend Engineer"}`, paginated `GET /api/v1/interviews?page=0&size=20`, `GET /api/v1/interviews/{id}`, `PUT /api/v1/interviews/{id}` with `{"role":"Backend Engineer","status":"IN_PROGRESS"}`, and `DELETE /api/v1/interviews/{id}`. Interview metadata is stored in PostgreSQL via `DATABASE_URL`; local runs can set `DATABASE_URL`, `DB_USER`, and `DB_PASSWORD`. Tests use an isolated in-memory H2 database.

The Spring Boot REST API is deployed at [ai-mock-interview-java-api.onrender.com](https://ai-mock-interview-java-api.onrender.com); its health endpoint is [`/actuator/health`](https://ai-mock-interview-java-api.onrender.com/actuator/health). It persists interview-session metadata to the Render PostgreSQL database. The root [`render.yaml`](render.yaml) defines the Java API, Express API, React static site, and a free PostgreSQL database. The database is temporary (30-day expiry); choose a paid plan or another managed database for persistent production data. The Express service needs at least one AI provider key configured in Render for AI generation and answer feedback; configure a supported transcription key to enable server-side voice transcription. Never commit or share provider keys.

## Planning templates

- [`planning/jira-backlog.csv`](planning/jira-backlog.csv) is a starter backlog for Jira CSV import.
- [`planning/interview-api-sprint-tracker.xlsx`](planning/interview-api-sprint-tracker.xlsx) is an Excel tracker with status validation, summary formulas, and a chart.

These are project-planning templates, not proof of prior professional Jira or Scrum experience.

## Security and limitations

- Never commit API keys, database passwords, JWT secrets, or real user resumes. `.env` files and uploaded resumes are excluded by `.gitignore`.
- Resume files are stored locally under `backend/uploads/`; Render's ephemeral filesystem does not persist them across deploys. Configure durable private storage and retention before using real resumes.
- Voice and camera features require browser permissions and may require HTTPS when deployed.
- The coding runner is disabled by default in production. Use Docker isolation before accepting untrusted code; do not enable unsandboxed production execution.
- The Render free PostgreSQL database expires after 30 days; use a persistent database for real user data.
- The main React/Express application and Java API are deployed as separate services; deploying the Java API alone does not deploy the interview website.

## Repository layout

```text
backend/
├── config/       # PostgreSQL connection
├── controllers/  # Express request handlers
├── middleware/   # Authentication and authorization
├── routes/       # Express API routes
├── services/     # AI, resume, transcription, and reporting logic
├── migrations/   # Versioned PostgreSQL schema migrations
├── scripts/      # Database migration and service startup
├── tests/        # Jest tests
├── uploads/      # Local resume uploads (ignored by Git)
└── frontend/     # React + Vite application
services/
└── interview-api/ # Spring Boot REST API
planning/          # Jira CSV and Excel tracker
```
