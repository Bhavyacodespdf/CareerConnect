# Checkpoint Log

| Checkpoint | Evidence | Status |
|---|---|---|
| D1-A Requirements/assumptions | Assumptions adopted from problem statement §2.5; documented in README (pending Day 5 polish) | Done |
| D1-B Candidate classes & responsibilities | `docs/responsibility-table.md` (13 classes) | Done |
| D1-C Project skeleton + core entities | `src/main/java/com/careerconnect/model` — compiles; constructor validation demonstrated | Done |
| D1-D Repository contracts + in-memory impls | `repository` package; save/find/list shown in `DomainDemo` | Done |
| D2-A Eligibility Strategy | `eligibility` package; eligible + ineligible with reasons; policy substitution demonstrated | Done |
| D2-B Application workflow + transitions | `ApplicationService`; duplicate + invalid transition rejected in `DomainDemo` (14/14 checks pass) | Done |
| D2-C Class diagram + responsibility table | `docs/lld-class-diagram.puml`, `docs/responsibility-table.md` | Done |
| D2-D Two sequence diagrams | `docs/sequence-apply.puml`, `docs/sequence-chat.puml` (normal + failure paths) | Done |
| D3-B REST resource model & endpoint table | `docs/api-contract.md` | Done |
| D3-C Spring Boot project, DTOs, validation, exception handler | `pom.xml`, `api/dto`, `GlobalExceptionHandler`, `AppConfig` composition root | Done |
| D3-D + D4-A All non-chat endpoints | 4 controllers; verified via `curl-tests.sh` | Done (verify locally) |
| D3-A HLD diagram + system-design answers | `docs/hld-architecture.png`, `docs/hld-decisions.md` | Done |
| D4-B ChatClient + OllamaChatClient adapter | `chat/` package; configurable URL/model/timeouts | Done (verify locally) |
| D4-C CareerAssistantService with verified context | FAQ, eligibility explanation, preparation, profile summary + write-request guardrail | Done (verify locally) |
| D4-D Timeout + Ollama-unavailable handling | `ChatUnavailableException` -> 503 in `GlobalExceptionHandler`; T-17 in Postman | Done (verify locally) |
| D5-* Integration/demo/docs | Saturday morning | Pending |

Run evidence: `javac -d target/classes $(find src -name "*.java") && java -cp target/classes com.careerconnect.DomainDemo` → **14 passed, 0 failed**.
