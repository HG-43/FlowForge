# FlowForge

Enterprise-grade workflow automation platform for project management, task tracking, real-time collaboration, and productivity analytics.

## Stack

| Layer | Technologies |
|-------|-------------|
| Backend | Java 17, Spring Boot 3, Spring Security, JWT, JPA/Hibernate, PostgreSQL, Redis, WebSocket/STOMP |
| Frontend | React 18, Vite, Tailwind CSS, Axios, React Router, Recharts |
| DevOps | Docker, Docker Compose, GitHub Actions |

## Features

- **Authentication** — JWT + BCrypt, roles: Admin, Manager, Employee
- **Projects** — Create, assign members, deadlines, status workflow
- **Tasks** — Priorities, due dates, comments, attachments, progress, filters & pagination
- **Real-time** — WebSocket notifications for assignments, comments, completions, overdue alerts
- **Automation** — Scheduled deadline reminders, overdue alerts, weekly reports
- **Analytics** — Dashboard metrics, task breakdowns, team workload (Redis-cached)
- **Files** — Multipart uploads (local disk or AWS S3)
- **API docs** — Swagger UI at `/api/swagger-ui.html`

## Quick Start (Docker)

```bash
docker compose up --build
```

| Service | URL |
|---------|-----|
| Frontend | http://localhost:3000 |
| Backend API | http://localhost:8080/api |
| Swagger UI | http://localhost:8080/api/swagger-ui.html |

### Demo accounts

| Email | Password | Role |
|-------|----------|------|
| admin@flowforge.io | Admin@123 | ADMIN |
| manager@flowforge.io | Manager@123 | MANAGER |
| employee@flowforge.io | Employee@123 | EMPLOYEE |

## Local Development

### Prerequisites

- Java 17+, Maven 3.9+
- Node.js 20+
- PostgreSQL 16, Redis 7

### Backend

```bash
cd backend
# Start PostgreSQL & Redis, then:
mvn spring-boot:run
```

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173 — API proxied to port 8080.

## Postman

Import `postman/FlowForge.postman_collection.json`. Run **Auth → Login** first; the collection auto-saves the JWT.

## Project Structure

```
FlowForge/
├── backend/src/main/java/com/flowforge/
│   ├── config/          # Security, Redis, WebSocket, OpenAPI
│   ├── controller/      # REST endpoints
│   ├── service/         # Business logic
│   ├── repository/      # JPA repositories
│   ├── entity/          # JPA entities
│   ├── dto/             # Request/response DTOs
│   ├── security/        # JWT filter, UserDetails
│   ├── websocket/       # STOMP notification publisher
│   ├── scheduler/       # Workflow automation jobs
│   └── exception/       # Global exception handler
├── frontend/src/
│   ├── api/             # Axios client & services
│   ├── components/      # Layout, badges, routes
│   ├── context/         # Auth context
│   ├── hooks/           # WebSocket notifications
│   └── pages/           # Dashboard, projects, tasks, analytics
├── docker-compose.yml
└── .github/workflows/ci.yml
```

## Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `JWT_SECRET` | (dev default) | HMAC secret for JWT |
| `DB_HOST` | localhost | PostgreSQL host |
| `REDIS_HOST` | localhost | Redis host |
| `STORAGE_TYPE` | local | `local` or `s3` |
| `AWS_S3_BUCKET` | — | S3 bucket when using S3 storage |
| `CORS_ORIGINS` | localhost:5173 | Allowed frontend origins |

## License

MIT
