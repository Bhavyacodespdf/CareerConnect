# CareerConnect AI — REST API Contract (Day 3)

Base URL: `http://localhost:8080`

| Method | Path | Purpose | Status Codes |
|---|---|---|---|
| POST | /api/students | Create student | 201, 400, 409 |
| GET | /api/students/{studentId} | Retrieve student | 200, 404 |
| PUT | /api/students/{studentId} | Update full profile (email immutable) | 200, 400, 404 |
| POST | /api/companies | Create company | 201, 400, 409 |
| GET | /api/companies/{companyId} | Retrieve company | 200, 404 |
| POST | /api/drives | Create placement drive | 201, 400, 404 |
| GET | /api/drives?companyId=&role=&status=&location= | List/filter drives | 200 |
| GET | /api/drives/{driveId} | Retrieve drive | 200, 404 |
| GET | /api/drives/{driveId}/eligibility/{studentId} | Evaluate eligibility with reasons | 200, 404 |
| POST | /api/drives/{driveId}/applications | Submit application | 201, 400, 404, 409 |
| GET | /api/students/{studentId}/applications | List student applications | 200, 404 |
| GET | /api/applications/{applicationId} | Retrieve application | 200, 404 |
| PATCH | /api/applications/{applicationId}/status | Update status | 200, 400, 404, 409 |
| POST | /api/chat | AI career assistant (Day 4) | 200, 400, 404, 503 |

## Design decisions (rule 7.5)
- Nouns + plural resources; application submission nested under its drive (`/drives/{id}/applications`).
- DTO records at the boundary; entities never serialized directly.
- `@Valid` for structural validation; business rules in services/entities.
- One `@RestControllerAdvice` maps every failure to the standard error contract.
- Ineligible application returns **400 STUDENT_NOT_ELIGIBLE** (documented choice for T-08); duplicates return **409 DUPLICATE_APPLICATION**.
- Unknown enum in PATCH status returns **400 UNKNOWN_STATUS**; a known-but-disallowed transition returns **409 INVALID_STATUS_TRANSITION**.

## Examples

### Create student — POST /api/students → 201
```json
{
  "name": "Asha Verma", "email": "asha@example.edu", "programme": "B.Tech CSE",
  "graduationYear": 2027, "cgpa": 8.4, "activeBacklogs": 0,
  "skills": ["Java", "Spring Boot", "SQL"]
}
```

### Create drive — POST /api/drives → 201
```json
{
  "companyId": "CMP-001", "role": "Java Backend Developer", "location": "Noida",
  "packageLpa": 12.0, "deadline": "2026-07-25T23:59:00",
  "criteria": {
    "minCgpa": 7.5, "maxActiveBacklogs": 0, "requiredGraduationYear": 2027,
    "allowedProgrammes": ["B.Tech CSE", "B.Tech IT"],
    "requiredSkills": ["Java", "Spring Boot"]
  }
}
```

### Eligibility — GET /api/drives/DRV-101/eligibility/STU-002 → 200
```json
{
  "studentId": "STU-002", "driveId": "DRV-101", "eligible": false,
  "reasons": [
    "Minimum CGPA required: 7.5; current CGPA: 7.2",
    "Maximum active backlogs allowed: 0; current backlogs: 1",
    "Missing required skill: spring boot"
  ]
}
```

### Error contract (section 7.4) — duplicate application → 409
```json
{
  "timestamp": "2026-07-16T11:30:00", "status": 409,
  "code": "DUPLICATE_APPLICATION",
  "message": "Student STU-001 has already applied to drive DRV-101.",
  "path": "/api/drives/DRV-101/applications"
}
```
