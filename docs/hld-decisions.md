# HLD System-Design Decisions (section 6.2)

**Scalability.** Read-heavy endpoints are `GET /api/drives` (every student browses drives) and eligibility checks. The Spring Boot app holds no session state, so it can scale horizontally behind a load balancer; only the storage layer must be shared. Write paths (applications, status updates) are lower-volume and consistency-bound.

**Load balancing.** A load balancer sits between clients and the (potentially multiple) stateless backend instances — shown conceptually in the HLD; the prototype runs one instance.

**Availability.** The Career Assistant module is isolated behind the `ChatClient` adapter with finite timeouts. If Ollama is down or slow, `/api/chat` returns a controlled 503 while every placement API continues to work (verified in test T-17). Core business logic never calls the chatbot.

**Consistency.** Duplicate-application prevention and status transitions must be strongly consistent: two concurrent submissions must not both succeed, and an application must never reach an illegal state — these are correctness invariants. FAQ/chat responses are advisory text; a stale or regenerated answer harms nothing.

**Caching.** Safe candidate: the drive listing (`GET /api/drives`) — read-heavy, tolerates brief staleness. Invalidation: evict on drive create/close, or a short TTL (e.g. 60s). Never cache eligibility or application state.

**SQL vs NoSQL.** A relational database (e.g. PostgreSQL) fits production: students/drives/applications are structured, relational (application → student + drive), and need transactions plus a unique constraint on (studentId, driveId) — exactly what SQL provides. NoSQL offers no advantage at this scale or shape.

**Partitioning.** Future partition key: graduation year (placement activity is cohort-scoped). Hot-partition risk: the current graduating batch receives nearly all traffic, so year-only partitioning concentrates load; a composite key (year + campus) would spread it.

**CAP trade-off.** CP-like: application submission — under a partition, reject/delay rather than risk duplicate applications. AP-like: drive listing / FAQ — serving slightly stale drive data during a partition is acceptable to preserve availability.
