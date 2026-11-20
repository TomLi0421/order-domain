# order-domain

Monorepo for a two-account **paper limit order book**. Alice (`1001`) and Bob (`1002`) deposit cash, place limit orders, and match on price-time priority. The matching logic lives in the Java backend; a Next.js app in `frontend/` is scaffolded for a future UI.

| Path | Role |
|------|------|
| [`backend/`](backend/) | Spring Boot REST API, interactive CLI, order book, matching engine |
| [`frontend/`](frontend/) | Next.js 16 app (default template; not wired to the API yet) |

## Prerequisites

- **Java 25+** for the backend (compiler release 25; `Executor` uses `List.getLast()`).
- **Node.js** (LTS) for the frontend.

## Backend (API and CLI)

From [`backend/`](backend/):

```bash
cd backend
./mvnw test
./mvnw spring-boot:run
```

The API listens on **http://localhost:8080** (`/api/v1/...`). Run `com.orderdomain.Main` in the IDE for the interactive CLI.

The engine is thread-safe with per-symbol locks for book and match work, and per-account locks for cash and fills; book, tape, and balance reads return snapshots or values taken under those locks. Details: **[backend/README.md](backend/README.md#concurrency)**.

Basic JMH benchmark (run command and results): **[backend/README.md](backend/README.md#benchmark)**.

Full REST reference, curl demos, CLI commands, matching rules, and package layout: **[backend/README.md](backend/README.md)**.

## Frontend

From [`frontend/`](frontend/):

```bash
cd frontend
npm install
npm run dev
```

Open **http://localhost:3000**. See [frontend/README.md](frontend/README.md) for Next.js defaults.

## Verify the backend

Agent skill [`.cursor/skills/verify-order-domain/`](.cursor/skills/verify-order-domain/) drives the CLI through deposits, orders, matches, cancels, book display, and the trade tape for Alice and Bob.

## Out of scope (current phase)

WebSocket fan-out, a connected trading UI, portfolio or short-sell checks, market orders, partial fills, persistence, auth, messaging, and extra accounts. Listed in detail in [backend/README.md](backend/README.md#not-in-this-phase).
