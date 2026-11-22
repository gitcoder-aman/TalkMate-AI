# TalkMate AI - Backend API & AI Engine

The Spring Boot backend and AI engine powering **TalkMate AI** — a conversational, full-stack AI development companion that generates, edits, and previews web applications in real time.

---

## 🌟 Key Features

- **Real-Time AI Streaming**: Server-Sent Events (SSE) streaming with Spring AI and Google Gemini for real-time token, thought, tool log, and multi-file code editing events.
- **Project Context & RAG (Retrieval-Augmented Generation)**:
  - Vector embeddings powered by Google Gemini Embeddings (`gemini-embedding-001`, 768 dimensions).
  - PostgreSQL with `pgvector` extension for cosine distance similarity retrieval.
  - Project-isolated context search and automatic chunk cleanup on file/project deletion.
- **S3-Compatible Storage (MinIO)**:
  - Object storage for all project files and template starters.
  - Direct atomic file updates (`PUT /api/projects/{id}/files/{*path}`).
  - Full project export as `.zip` downloads.
- **Security & Multi-Tenancy**:
  - Stateless JWT Authentication with BCrypt password hashing.
  - Role-Based Access Control (RBAC): `OWNER`, `EDITOR`, and `VIEWER` with granular Spring Expression Language (`@PreAuthorize`) security.
- **Subscriptions & Token Usage**:
  - Stripe integration with webhook processing for plans and subscriptions.
  - Daily token usage tracking and tier-based limits.

---

## 🛠 Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Java 21 / Java 23 (Tested with Eclipse Temurin JDK 23) |
| **Framework** | Spring Boot 3.x, Spring Web, Spring Security |
| **AI Integration** | Spring AI (Google GenAI Gemini Flash & Embeddings) |
| **Relational Database** | PostgreSQL 18 |
| **Vector Database** | `pgvector` (0.8.1) |
| **Object Storage** | MinIO (S3-compatible) |
| **Payments** | Stripe Java SDK & Webhooks |
| **Build Tool** | Apache Maven (via `./mvnw` wrapper) |
| **Containerization** | Docker & Docker Compose |

---

## 📋 Prerequisites

1. **JDK 21 or 23**: Ensure `JAVA_HOME` is set.
2. **Docker & Docker Compose**: For PostgreSQL (pgvector) and MinIO services.
3. **Google Gemini API Key**: Obtainable from Google AI Studio.

---

## ⚙️ Configuration & Environment Variables

Create or update the `.env` file in the `talkmate-ai` directory:

```env
# Gemini API Key for Chat & Embeddings
GEMINI_API_KEY=your_gemini_api_key_here

# JWT Authentication Secret
JWT_SECRET_KEY=your_jwt_secret_key_minimum_256_bits_here

# MinIO Object Storage Credentials
MIN_IO_ACCESS_KEY=minioadmin
MIN_IO_SECRET_KEY=minioadmin123

# Stripe Payment & Webhook Keys
STRIPE_SECRET_KEY=sk_test_your_stripe_secret_key
WEBHOOK_SECRET_KEY=whsec_your_stripe_webhook_secret
```

### Services Docker Compose (`services.docker-compose.yml`)

The backend requires PostgreSQL with pgvector and MinIO running:

- **PostgreSQL (pgvector)**: Port `9010` (mapped from container `5432`)
  - Database: `pgvector-test`
  - User: `user` | Password: `password`
- **MinIO API**: Port `9000`
- **MinIO Console**: Port `9001` (`http://localhost:9001`)
  - Username: `minioadmin` | Password: `minioadmin123`

---

## 🚀 Running the Backend

### Option 1: Using the Root Startup Script (Recommended)

From the project root:

```bash
./start-backend.sh
```

This script automatically:
1. Sets `JAVA_HOME` to your JDK path.
2. Spins up the pgvector and MinIO Docker containers (`docker compose up -d`).
3. Exports environment variables from `.env`.
4. Starts the Spring Boot application on port `8080`.

### Option 2: Manual Start

```bash
# 1. Start Docker dependencies
docker compose -f services.docker-compose.yml up -d

# 2. Compile and run Spring Boot
./mvnw spring-boot:run
```

Once started, the backend is accessible at:
- **API Base URL**: `http://localhost:8080`
- **Swagger / OpenAPI**: `http://localhost:8080/swagger-ui.html`

---

## 📡 Key API Endpoints

### 1. Authentication (`/api/auth`)
- `POST /api/auth/signup` - Register a new user
- `POST /api/auth/login` - Authenticate and obtain JWT token
- `GET /api/auth/me` - Get current authenticated user profile

### 2. Projects (`/api/projects`)
- `GET /api/projects` - List all accessible projects for current user
- `POST /api/projects` - Create a new project scaffolded from template
- `GET /api/projects/{id}` - Get detailed project metadata and role
- `PATCH /api/projects/{id}` - Rename project
- `DELETE /api/projects/{id}` - Soft-delete project & clear vector embeddings
- `GET /api/projects/{id}/download` - Download project files as a `.zip` archive

### 3. AI Chat & Code Streaming (`/api/chat`)
- `POST /api/chat/stream` - SSE streaming chat endpoint
  - **Payload**: `{"projectId": 123, "message": "Create a responsive navbar"}`
  - **Response**: Server-Sent Events with structured event blocks (`THOUGHT`, `MESSAGE`, `TOOL_LOG`, `FILE_EDIT`).

### 4. File Management (`/api/projects/{id}/files`)
- `GET /api/projects/{id}/files` - Get project file tree
- `GET /api/projects/{id}/files/{*path}` - Fetch content of a specific file
- `PUT /api/projects/{id}/files/{*path}` - Save/update file directly to MinIO and sync vector index

### 5. Collaboration (`/api/projects/{id}/members`)
- `GET /api/projects/{id}/members` - List collaborators
- `POST /api/projects/{id}/members` - Invite member with role (`EDITOR`, `VIEWER`)
- `DELETE /api/projects/{id}/members/{memberId}` - Remove collaborator

---

## 🧪 Testing

To run unit and integration tests:

```bash
./mvnw test
```
