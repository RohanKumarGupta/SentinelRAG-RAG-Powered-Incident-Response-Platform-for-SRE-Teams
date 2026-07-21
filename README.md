# SentinelRAG

**RAG-Powered Incident Response Platform for SRE Teams**

SentinelRAG combines live incident war-rooms with AI-powered Retrieval-Augmented Generation (RAG) to help engineering teams respond to incidents faster using their own historical postmortems, runbooks, and operational docs.

## Architecture

```
┌──────────────────────────────────────────────────────────────┐
│                       React Frontend                          │
│  Dashboard │ War Room (WS) │ Copilot (SSE) │ Analytics       │
└───────────────────────┬──────────────────────────────────────┘
                        │ HTTP / WebSocket / SSE
┌───────────────────────┴──────────────────────────────────────┐
│                     API Gateway (8080)                         │
│            JWT validation · Rate limiting · CORS              │
└───────────────────────┬──────────────────────────────────────┘
                        │
        ┌───────────────┼───────────────────────┐
        │               │                       │
┌───────┴──────┐ ┌──────┴───────┐ ┌─────────────┴──────────┐
│ Auth Service │ │  Incident    │ │   Ingestion Service    │
│    (8081)    │ │  Service     │ │      (8083)            │
│ JWT+BCrypt   │ │  (8082)      │ │ PDF/MD parsing         │
│ Teams/Users  │ │ WebSocket    │ │ Chunking → Kafka       │
└──────────────┘ │ War Rooms    │ └──────────┬─────────────┘
                 │ Kafka events │            │
                 └──────┬───────┘   ┌────────┴──────────┐
                        │           │ Embedding Indexer  │
                        │           │     (8084)         │
                        │           │ Spring AI → pgvec  │
                        │           └────────┬───────────┘
                        │                    │
                        │           ┌────────┴───────────┐
                        │           │ RAG Query Service   │
                        │           │     (8085)          │
                        │           │ Hybrid retrieval    │
                        │           │ + LLM streaming     │
                        │           └────────────────────┘
                        │
        ┌───────────────┼───────────────────────┐
        │               │                       │
┌───────┴──────┐ ┌──────┴───────┐ ┌─────────────┴──────┐
│ Postmortem   │ │  Analytics   │ │  Notification      │
│ Service      │ │  Service     │ │  Service (8088)    │
│   (8086)     │ │   (8087)     │ │ Email + Webhook    │
│ RAG drafts   │ │ MTTR + Gaps  │ │ via Kafka events   │
└──────────────┘ └──────────────┘ └────────────────────┘
```

## Tech Stack

| Layer | Technology |
|-------|-----------|
| **Backend** | Java 21, Spring Boot 3.3, Spring Cloud (Eureka, Config, Gateway) |
| **AI/RAG** | Spring AI, OpenAI API (or compatible), pgvector cosine similarity |
| **Database** | PostgreSQL 16 + pgvector extension |
| **Messaging** | Apache Kafka (KRaft mode, no ZooKeeper) |
| **Cache** | Redis 7 |
| **Frontend** | React 18, TypeScript, Tailwind CSS, Recharts, Zustand |
| **Infra** | Docker Compose, multi-stage Dockerfiles |

## Services

| Service | Port | Description |
|---------|------|-------------|
| `discovery-server` | 8761 | Eureka service registry |
| `config-server` | 8888 | Spring Cloud Config (native profile) |
| `api-gateway` | 8080 | Spring Cloud Gateway with JWT filter + rate limiting |
| `auth-service` | 8081 | User/team registration, JWT auth with refresh rotation |
| `incident-service` | 8082 | Incident CRUD, WebSocket war rooms, Kafka events |
| `ingestion-service` | 8083 | Document upload, parsing (PDF/MD/TXT), chunking |
| `embedding-indexer-service` | 8084 | Kafka consumer → Spring AI embedding → pgvector storage |
| `rag-query-service` | 8085 | Hybrid retrieval (vector + FTS), reranking, SSE streaming |
| `postmortem-service` | 8086 | AI-generated postmortem drafts from resolved incidents |
| `analytics-service` | 8087 | MTTR calculation, knowledge gap scoring, scheduled recalc |
| `notification-service` | 8088 | Email (Mailhog dev) + webhook notifications |
| `frontend` | 5173 | React SPA with dark ops-dashboard theme |

## Quick Start

### Prerequisites

- Docker & Docker Compose
- (Optional) An OpenAI API key for real LLM/embedding responses

### 1. Clone & Configure

```bash
cd sentinelrag
cp .env.example .env
# Edit .env to set your OPENAI_API_KEY (optional — stubs work without it)
```

### 2. Launch Everything

```bash
docker-compose up --build
```

This starts all infrastructure (Postgres+pgvector, Redis, Kafka, Mailhog) and all 11 microservices + frontend.

### 3. Access the Platform

| Component | URL |
|-----------|-----|
| **Frontend** | http://localhost:5173 |
| **API Gateway** | http://localhost:8080 |
| **Eureka Dashboard** | http://localhost:8761 |
| **Mailhog (emails)** | http://localhost:8025 |

### 4. First Steps

1. **Register** — create an account via the login page
2. **Upload a runbook** — go to Ingestion and upload a `.md` or `.pdf` file
3. **Declare an incident** — click "Declare Incident" on the dashboard
4. **Open the War Room** — click on the incident card
5. **Ask the Copilot** — use the RAG panel to query your docs with citations

## Development (without Docker)

### Backend

```bash
cd backend
mvn clean install -DskipTests   # Build all modules
# Start infra manually (Postgres, Redis, Kafka) then run each service
```

### Frontend

```bash
cd frontend
npm install
npm run dev    # http://localhost:5173 with proxy to :8080
```

## Kafka Topics

| Topic | Publisher | Consumers |
|-------|----------|-----------|
| `incident.declared` | incident-service | analytics, notification |
| `incident.resolved` | incident-service | analytics, notification, postmortem |
| `document.ingested` | ingestion-service | embedding-indexer |
| `chunk.embedded` | embedding-indexer | (future: analytics) |
| `postmortem.drafted` | postmortem-service | notification |

## Key Features

- **Real-time War Rooms** — WebSocket-based chat with message persistence
- **RAG Copilot** — SSE streaming responses with inline citations from team docs
- **Hybrid Retrieval** — pgvector cosine similarity + PostgreSQL full-text search
- **Auto Postmortems** — AI-generated drafts when incidents resolve, with human-in-the-loop editing
- **Knowledge Gap Radar** — Treemap visualization showing which services lack documentation
- **MTTR Analytics** — Mean Time to Resolve tracking by service
- **Multi-tenant** — Team-scoped data isolation across all services
- **Refresh Token Rotation** — Secure JWT auth with automatic token refresh

## Environment Variables

See [`.env.example`](.env.example) for the complete list. Key variables:

- `OPENAI_API_KEY` — Required for real RAG responses (stub works without it)
- `JWT_SECRET` — Minimum 32 characters, change in production
- `POSTGRES_PASSWORD` — Database password
- `WEBHOOK_URL` — Optional webhook for incident notifications

## License

MIT
