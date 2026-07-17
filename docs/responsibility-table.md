# CareerConnect AI — Class Responsibility (CRC) Table
Checkpoint D1-B / D2-C · 13 key classes (minimum required: 10)

| # | Class / Interface | Type | Responsibility (one sentence) | Collaborators |
|---|---|---|---|---|
| 1 | `Student` | Entity | Own student profile state; validate every field change (CGPA range, email format, non-negative backlogs). | StudentRepository |
| 2 | `Company` | Entity | Represent an organization participating in placements. | CompanyRepository, PlacementDrive |
| 3 | `PlacementDrive` | Entity | Hold role, deadline, package, criteria; enforce deadline-after-creation invariant; know if it is open. | Company, EligibilityCriteria, DriveRepository |
| 4 | `EligibilityCriteria` | Value object | Immutable, normalized eligibility configuration for one drive (assumption 4). | PlacementDrive, criteria strategies |
| 5 | `Application` | Entity | Represent one student-drive application; enforce the status-transition state machine internally. | ApplicationStatus, ApplicationRepository |
| 6 | `ApplicationStatus` | Enum | Define lifecycle states and the allowed-transition map (single source of truth). | Application |
| 7 | `EligibilityResult` | Value/result | Carry eligibility outcome plus explanatory reasons (FR-06). | EligibilityPolicy, ApplicationService |
| 8 | `EligibilityPolicy` | Interface (Strategy) | Contract for evaluating a student against a drive. | ApplicationService, CompositeEligibilityPolicy |
| 9 | `EligibilityCriterion` | Interface (Strategy unit) | Contract for one rule returning an optional failure reason. | CompositeEligibilityPolicy |
| 10 | `CompositeEligibilityPolicy` | Strategy | Run all configured criteria, collect every failure reason, produce the result. | CgpaCriterion, BacklogCriterion, ProgrammeCriterion, GraduationYearCriterion, SkillsCriterion |
| 11 | `StudentRepository` / `DriveRepository` / `ApplicationRepository` / `CompanyRepository` | Interfaces (Repository) | Abstract storage; hide in-memory maps from services; enable later H2/JPA swap. | In-memory implementations, services |
| 12 | `StudentService` / `DriveService` | Services | Create/retrieve students, companies, drives; enforce unique email and existing-company invariants. | Repositories |
| 13 | `ApplicationService` | Service | Coordinate eligibility check, deadline check, duplicate prevention, creation, history, and status updates. | EligibilityPolicy, all repositories, Application |

Planned for Day 3–4 (already positioned in the design):
`ChatClient` (interface), `OllamaChatClient` (Adapter), `CareerAssistantService`, DTOs, controllers, `@RestControllerAdvice` handler.

## Why each mandatory pattern (pattern rule, section 4.3–4.4)
- **Strategy (`EligibilityPolicy`)** — variation point: eligibility rules differ per drive and will keep changing (new criteria, instructor override). The demo (`DomainDemo`) shows the same service running with the full composite policy and a substituted CGPA-only policy without any service change.
- **Repository** — coupling problem: services must not know data lives in a `ConcurrentHashMap`. The interface allows an H2/JPA implementation later (optional enhancement) with zero service edits.
- **Adapter (`ChatClient` → `OllamaChatClient`)** — planned Day 4: business services must not construct Ollama JSON; the adapter translates and maps failures to a controlled 503.
