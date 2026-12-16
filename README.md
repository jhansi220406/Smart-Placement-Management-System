# Smart Placement Management System (learning MVP)

## Stack
Java 21, Spring Boot 3.4.4, Maven, Spring Web, Spring Data JPA, Hibernate, MySQL, Spring Security (HTTP Basic for this first learning milestone), HTML/CSS/JavaScript.

## Import into Eclipse
1. Extract the ZIP.
2. Eclipse → File → Import → Maven → Existing Maven Projects.
3. Select this project folder and Finish.
4. Wait for Maven downloads.
5. Create database: `CREATE DATABASE smart_placement;`
6. Edit `src/main/resources/application.properties` for your MySQL username/password.
7. Run `SmartPlacementApplication.java` as Java Application.

## First run note
Spring Security HTTP Basic is deliberately used in this first version so you can understand role-based endpoint protection before adding JWT. The application has no pre-created admin or recruiter account. Register those roles through `/api/auth/register` for local testing only. Do not allow public role selection in a real deployment.

## API endpoints
- POST `/api/auth/register` — create account (JSON below)
- GET `/api/jobs` — public job list
- GET `/api/companies` — public company list
- POST `/api/admin/companies` — ADMIN
- POST `/api/admin/jobs` — ADMIN
- GET `/api/admin/jobs` — ADMIN
- GET `/api/student/jobs` — STUDENT; includes eligibility result
- POST `/api/student/jobs/{jobId}/apply` — STUDENT
- GET `/api/student/applications` — STUDENT
- GET `/api/recruiter/jobs/{jobId}/applications` — RECRUITER
- PUT `/api/recruiter/applications/{id}/status` — RECRUITER

For protected APIs use HTTP Basic authentication with the registered email and password in Postman.

### Student registration JSON
```json
{
  "fullName":"Sample Student",
  "email":"student@example.com",
  "password":"Student@123",
  "role":"STUDENT",
  "branch":"IT",
  "cgpa":8.7,
  "activeBacklogs":0,
  "graduationYear":2028
}
```

### Admin registration JSON (local testing only)
```json
{"fullName":"Admin","email":"admin@example.com","password":"Admin@123","role":"ADMIN"}
```

### Add company (ADMIN)
```json
{"name":"Example Technologies","website":"https://example.com","description":"Software company"}
```

### Add job (ADMIN)
```json
{"title":"Graduate Engineer","companyId":1,"minimumCgpa":8.0,"maximumBacklogs":0,"eligibleBranches":"CSE,IT,ECE","graduationYear":2028,"applicationDeadline":"2027-06-30","description":"Entry-level role"}
```

### Change application status (RECRUITER)
```json
{"status":"SHORTLISTED"}
```

Eligibility means CGPA >= minimum, active backlogs <= maximum, graduation year matches, and branch appears in the comma-separated branch list.

This is a starter learning MVP, not production-ready. Before real use, add JWT, admin-controlled account creation, recruiter/company ownership checks, resume file storage, stronger DTO validation, error handling, pagination, tests and production database migrations.
