# Smart Internship Tracker

Production-ready web app to track internship applications with a Kanban pipeline, Supabase persistence, Gmail deadline reminders, and HuggingFace-based resume/job-description feedback.

## Repository Layout

- `frontend/` React (Vite) app (Vercel deployment)
- `backend/` Spring Boot REST API (Render deployment)

## Features

- Kanban-style pipeline (`Interested`, `Applied`, `Interviewing`, `Offer / Rejected`) with drag-and-drop
- Full CRUD for internship applications
- Resume upload (local filesystem storage on the backend) linked to application records
- Daily scheduled deadline reminders via Gmail SMTP (within 24 hours)
- AI analysis endpoint powered by HuggingFace Inference API (extracts key skills + feedback)

## Getting Started

### 1) Backend (Spring Boot)

Prereqs: Java 17+, connectivity to your Supabase Postgres instance, and valid Gmail + HuggingFace credentials.

Configure environment variables (examples below). Locally, run the backend with your preferred method (e.g., Maven).

Environment variables expected by the backend:

| Variable | Meaning |
|---|---|
| `SPRING_DATASOURCE_URL` | Supabase JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | Supabase DB user |
| `SPRING_DATASOURCE_PASSWORD` | Supabase DB password |
| `GMAIL_SMTP_USERNAME` | Gmail address used for SMTP auth |
| `GMAIL_SMTP_PASSWORD` | Gmail SMTP password (use Google App Passwords) |
| `GMAIL_FROM_ADDRESS` (optional) | `From:` address for emails |
| `HUGGINGFACE_API_TOKEN` | HuggingFace API token |
| `HUGGINGFACE_API_MODEL` (optional) | Model for key-skills extraction (defaults to `microsoft/phi-3-mini-4k-instruct`) |
| `CORS_ALLOWED_ORIGINS` (optional) | Comma-separated allowed origins (defaults to `http://localhost:5173`) |
| `RESUME_STORAGE_DIR` (optional) | Directory name for uploaded resumes (defaults to `uploads`) |
| `REMINDERS_CRON` (optional) | Cron for daily scheduler (defaults to `0 0 9 * * *` UTC) |

Supabase JDBC URL format (example):

`jdbc:postgresql://db.<project-ref>.supabase.co:5432/postgres?sslmode=require`

Once configured, the backend uses Flyway migrations to create:
- `users`
- `applications`
- `resume_documents`

### 2) Frontend (React + Vite)

Prereqs: Node.js + npm.

Create a Vite env var file (or set variables in your host environment):

| Variable | Meaning |
|---|---|
| `VITE_API_URL` | Backend base URL (e.g., `https://your-render-backend.onrender.com`) |

Run:

- `npm install`
- `npm run dev`

## Environment Variables (Summary)

### Frontend
- `VITE_API_URL`

### Backend
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `GMAIL_SMTP_USERNAME`
- `GMAIL_SMTP_PASSWORD`
- `GMAIL_FROM_ADDRESS` (optional)
- `HUGGINGFACE_API_TOKEN`
- `HUGGINGFACE_API_MODEL` (optional)
- `CORS_ALLOWED_ORIGINS` (optional)
- `RESUME_STORAGE_DIR` (optional)
- `REMINDERS_CRON` (optional)

## REST API (Backend)

- `POST /api/users` (create or fetch user by email)
- `GET /api/applications` (requires `X-User-Id` header)
- `POST /api/applications` (requires `X-User-Id` header)
- `PUT /api/applications/{applicationId}` (requires `X-User-Id`)
- `DELETE /api/applications/{applicationId}` (requires `X-User-Id`)
- `POST /api/applications/{applicationId}/resume` (multipart, requires `X-User-Id`)
- `DELETE /api/applications/{applicationId}/resume` (latest only, requires `X-User-Id`)
- `POST /api/ai/analyze` (body: `{ "text": "..." }`)

## Deployment

### Vercel (Frontend)

1. Build command: `npm run build`
2. Install command: `npm install`
3. Set environment variable: `VITE_API_URL` to your Render backend URL.

### Render (Backend)

1. Build command (typical Maven): `mvn clean package -DskipTests`
2. Start command: `java -jar target/tracker-*.jar`
3. Configure Render environment variables listed in this README.

## Technical Documentation

The generated PDF is in:
- `docs/technical-documentation.pdf`

