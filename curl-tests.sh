#!/bin/bash
# CareerConnect AI — Day 3 API test script (run while the app is up on :8080)
# Covers T-01, T-02, T-03, T-04, T-05, T-06, T-07, T-08, T-11, T-12, T-13
B=http://localhost:8080

step() { echo; echo "=== $1 ==="; }

step "T-01 Create valid student (expect 201)"
curl -s -w "\nHTTP %{http_code}\n" -X POST $B/api/students -H "Content-Type: application/json" -d '{
  "name":"Asha Verma","email":"asha@example.edu","programme":"B.Tech CSE",
  "graduationYear":2027,"cgpa":8.4,"activeBacklogs":0,"skills":["Java","Spring Boot","SQL"]}'

step "Create second student (ineligible profile)"
curl -s -w "\nHTTP %{http_code}\n" -X POST $B/api/students -H "Content-Type: application/json" -d '{
  "name":"Rohan Gupta","email":"rohan@example.edu","programme":"B.Tech CSE",
  "graduationYear":2027,"cgpa":7.2,"activeBacklogs":1,"skills":["Java","Python"]}'

step "T-02 Duplicate email (expect 409)"
curl -s -w "\nHTTP %{http_code}\n" -X POST $B/api/students -H "Content-Type: application/json" -d '{
  "name":"Fake","email":"asha@example.edu","programme":"MCA",
  "graduationYear":2027,"cgpa":9.0,"activeBacklogs":0,"skills":[]}'

step "T-13 Blank/invalid fields (expect 400)"
curl -s -w "\nHTTP %{http_code}\n" -X POST $B/api/students -H "Content-Type: application/json" -d '{
  "name":"","email":"not-an-email","programme":"MCA",
  "graduationYear":2027,"cgpa":11.5,"activeBacklogs":-1}'

step "Create company (expect 201)"
curl -s -w "\nHTTP %{http_code}\n" -X POST $B/api/companies -H "Content-Type: application/json" -d '{
  "name":"TechNova Systems","sector":"IT Services","description":"Backend product engineering."}'

step "T-03 Drive for unknown company (expect 404)"
curl -s -w "\nHTTP %{http_code}\n" -X POST $B/api/drives -H "Content-Type: application/json" -d '{
  "companyId":"CMP-999","role":"Ghost","location":"Nowhere","packageLpa":5.0,
  "deadline":"2026-07-25T23:59:00"}'

step "Create real drive (expect 201)"
curl -s -w "\nHTTP %{http_code}\n" -X POST $B/api/drives -H "Content-Type: application/json" -d '{
  "companyId":"CMP-001","role":"Java Backend Developer","location":"Noida","packageLpa":12.0,
  "deadline":"2026-07-25T23:59:00",
  "criteria":{"minCgpa":7.5,"maxActiveBacklogs":0,"requiredGraduationYear":2027,
              "allowedProgrammes":["B.Tech CSE","B.Tech IT"],"requiredSkills":["Java","Spring Boot"]}}'

step "FR-05 List drives with filter"
curl -s -w "\nHTTP %{http_code}\n" "$B/api/drives?role=java&status=OPEN"

step "T-04 Eligible student (expect eligible=true)"
curl -s -w "\nHTTP %{http_code}\n" $B/api/drives/DRV-101/eligibility/STU-001

step "T-05 Ineligible student (expect eligible=false with reasons)"
curl -s -w "\nHTTP %{http_code}\n" $B/api/drives/DRV-101/eligibility/STU-002

step "T-06 Eligible application (expect 201)"
curl -s -w "\nHTTP %{http_code}\n" -X POST $B/api/drives/DRV-101/applications \
  -H "Content-Type: application/json" -d '{"studentId":"STU-001"}'

step "T-07 Duplicate application (expect 409)"
curl -s -w "\nHTTP %{http_code}\n" -X POST $B/api/drives/DRV-101/applications \
  -H "Content-Type: application/json" -d '{"studentId":"STU-001"}'

step "T-08 Ineligible application (expect 400)"
curl -s -w "\nHTTP %{http_code}\n" -X POST $B/api/drives/DRV-101/applications \
  -H "Content-Type: application/json" -d '{"studentId":"STU-002"}'

step "T-10 Valid transition SUBMITTED->UNDER_REVIEW (expect 200)"
curl -s -w "\nHTTP %{http_code}\n" -X PATCH $B/api/applications/APP-501/status \
  -H "Content-Type: application/json" -d '{"status":"UNDER_REVIEW"}'

step "T-11 Invalid transition UNDER_REVIEW->SELECTED (expect 409)"
curl -s -w "\nHTTP %{http_code}\n" -X PATCH $B/api/applications/APP-501/status \
  -H "Content-Type: application/json" -d '{"status":"SELECTED"}'

step "T-12 Unknown resource (expect 404)"
curl -s -w "\nHTTP %{http_code}\n" $B/api/students/STU-999

step "FR-08 Applications by student"
curl -s -w "\nHTTP %{http_code}\n" $B/api/students/STU-001/applications
