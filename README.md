# CareerConnect AI

AI-Enhanced Campus Placement and Career Assistance Platform — Career Accelerator Program capstone.

A Spring Boot backend managing students, companies, placement drives, configurable eligibility rules, and applications, with an advisory AI career assistant served by a **local LLM through Ollama**.

## Features
- Student, company, and placement-drive management (in-memory repositories)
- Deterministic eligibility evaluation with human-readable **reasons** (not just a boolean)
- Application workflow: duplicate prevention, deadline check, and an enforced status state machine
  (`SUBMITTED → UNDER_REVIEW → SHORTLISTED → SELECTED`, with `REJECTED`/`WITHDRAWN` branches)
- REST API with DTOs, `@Valid` structural validation, and a standard error contract via `@RestControllerAdvice`
- AI career assistant (`POST /api/chat`): FAQ, eligibility explanation, preparation guidance, profile summary —
  grounded in **verified application context**, advisory-only, with guardrails and controlled 503 failure

## Technology Requirements
- Java 17+ (built/tested with 17–21)
- Maven 3.8+
- [Ollama](https://ollama.com) installed locally for the chatbot (core APIs work without it)

## Setup & Run

### 1. Start Ollama and pull a model
```bash
ollama pull llama3.2       # or your instructor-approved model
ollama serve               # usually already running as a service after install
```

### 2. Configure (src/main/resources/application.properties)
```properties
ollama.base-url=http://localhost:11434
ollama.model=llama3.2
ollama.connect-timeout-seconds=3
ollama.read-timeout-seconds=60
```
Change `ollama.model` to whichever model you pulled. Nothing is hard-coded (NFR-06).

### 3. Run the application
```bash
mvn spring-boot:run
```
App starts on `http://localhost:8080`.

### 4. (Optional) Run the framework-free domain demo
The entire business core runs without Spring or Ollama:
```bash
javac -d target/classes $(find src -name "*.java" ! -path "*api*" ! -path "*config*" ! -name "CareerConnectApplication.java" ! -name "OllamaChatClient.java")
java -cp target/classes com.careerconnect.DomainDemo
```
Expected: **14 passed, 0 failed**.

## Sample Data / Initialization Sequence
Run `./curl-tests.sh` (app must be up), or import `postman/CareerConnectAI.postman_collection.json`
and run the folders top-to-bottom: Students → Companies → Drives → Applications → AI Assistant.
IDs are generated deterministically: first student `STU-001`, first company `CMP-001`,
first drive `DRV-101`, first application `APP-501`.

## Endpoint Summary
See `docs/api-contract.md` for the full table, examples, and the standard error contract.
Highlights: `POST /api/students`, `POST /api/drives`,
`GET /api/drives/{driveId}/eligibility/{studentId}`,
`POST /api/drives/{driveId}/applications`,
`PATCH /api/applications/{id}/status`, `POST /api/chat`.

## Design Patterns and Where They Are Used
| Pattern | Where | Problem it solves |
|---|---|---|
| **Strategy** | `eligibility/EligibilityPolicy`, `CompositeEligibilityPolicy`, five `EligibilityCriterion` classes | Eligibility rules are the system's main variation point; policies can be substituted/recomposed without touching services (demonstrated in `DomainDemo`). |
| **Adapter** | `chat/ChatClient` (interface) → `chat/OllamaChatClient` | Services never see Ollama's JSON, URL, or failure modes; the runtime can be swapped or mocked. Failures map to a controlled 503. |
| **Repository** | `repository/*Repository` interfaces + in-memory implementations | Services are storage-agnostic; H2/JPA could replace maps with zero service changes. |

Design artefacts: `docs/` — class diagram, two sequence diagrams (apply + chat with failure path),
application state diagram, HLD architecture, HLD decisions, CRC responsibility table, checkpoint log.

## Known Limitations & Future Work
- In-memory storage: data resets on restart (by design for the 5-day scope); production would use PostgreSQL.
- No authentication/authorization (out of scope per problem statement).
- Coordinator actions are not permission-separated from student actions.
- Chatbot has no conversation history; each request is independent.
- Future: H2/JPA persistence, OpenAPI docs, drive-listing cache with TTL, Observer-based status notifications.
