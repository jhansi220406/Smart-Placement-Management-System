# Folder hierarchy

```text
SmartPlacementManagementSystem/
├── pom.xml
├── README.md
├── PROJECT_STRUCTURE.md
├── src/main/java/com/placement/
│   ├── SmartPlacementApplication.java
│   ├── config/SecurityConfig.java
│   ├── controller/
│   │   ├── AuthController.java
│   │   ├── PublicController.java
│   │   ├── AdminController.java
│   │   ├── StudentController.java
│   │   └── RecruiterController.java
│   ├── dto/
│   │   ├── RegisterRequest.java
│   │   ├── CompanyRequest.java
│   │   ├── JobRequest.java
│   │   └── StatusRequest.java
│   ├── model/
│   │   ├── Student.java
│   │   ├── Company.java
│   │   ├── Job.java
│   │   ├── JobApplication.java
│   │   ├── Role.java
│   │   └── ApplicationStatus.java
│   ├── repository/
│   │   ├── StudentRepository.java
│   │   ├── CompanyRepository.java
│   │   ├── JobRepository.java
│   │   └── JobApplicationRepository.java
│   └── service/PlacementService.java
├── src/main/resources/application.properties
└── frontend/
    ├── index.html
    ├── style.css
    └── app.js
```

## Responsibility of each layer
- model: Java objects mapped to database tables.
- repository: Spring Data JPA interfaces for database access.
- service: business rules such as eligibility and duplicate-application checks.
- controller: HTTP endpoints and request/response handling.
- dto: validated request data received from the frontend.
- config: security rules for role-protected APIs.

## Request flow example
Student clicks Apply → StudentController receives request → PlacementService checks the student's eligibility and duplicate application → JobApplicationRepository saves it → Hibernate sends SQL to MySQL → controller returns JSON.
