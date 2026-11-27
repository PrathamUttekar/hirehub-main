# 🎓 HireHub — Technical Interview Master Guide

> **A Comprehensive Engineering Breakdown for Freshers & Junior Developers**  
> Use this document to revise the architecture, design choices, security fixes, and interview answers for your **HireHub** project.

---

## 📌 1. Project Elevator Pitch

### The 30-Second Version (Quick Pitch)
> *"HireHub is a full-stack job board and recruitment platform built with Java 25, Spring Boot, Spring Security with stateless JWT, and MySQL. It features role-based access control (RBAC) across Candidates, Recruiters, and Admins. Candidates can configure rich profiles, upload PDF resumes, and apply with duplicate prevention. Recruiters can publish jobs, review applicants, and securely stream resumes, triggering automated email notifications upon status changes."*

### The 60-Second Version (Deep Technical Pitch)
> *"HireHub is an enterprise-grade recruitment platform designed around a clean layered REST architecture: Controllers, DTOs with Jakarta Validation, Services, and Spring Data JPA Repositories mapped to a MySQL database.*  
>  
> *For security, it uses a stateless Spring Security filter chain with JJWT and BCrypt hashing. While fast prototypes often suffer from critical security gaps, I performed a thorough security and integrity overhaul on HireHub: eliminating Insecure Direct Object References (IDOR), establishing strict role-whitelisting to prevent privilege escalation, enforcing database compound unique constraints to stop duplicate applications, and implementing safe multipart file streaming with path-traversal sanitization."*

---

## 🏗️ 2. Architectural Blueprint & Data Flow

```mermaid
flowchart TD
    subgraph Client ["Client Layer (Browser)"]
        UI["Tailwind CSS + Vanilla JS UI"]
        API_CLIENT["api.js (Centralized HTTP Client)"]
    end

    subgraph Security ["Security & Auth Layer"]
        CORS["CorsConfig (Explicit Origin Whitelist)"]
        FILTER["JwtFilter (OncePerRequestFilter)"]
        UTIL["JwtUtil (HMAC-SHA256 Token Parser)"]
    end

    subgraph Controller ["Web / REST Layer"]
        AUTH_CTRL["AuthController (/api/login, /api/register)"]
        JOB_CTRL["JobController (/api/jobs)"]
        APP_CTRL["ApplicationController (/api/applications)"]
        PROF_CTRL["ProfileController (/api/profile)"]
        RESUME_CTRL["ResumeController (/api/resume)"]
        ADVICE["ApiExceptionHandler (@RestControllerAdvice)"]
    end

    subgraph Service ["Business Logic Layer"]
        USER_SRV["UserService"]
        JOB_SRV["JobService"]
        APP_SRV["ApplicationService"]
        EMAIL_SRV["EmailService (JavaMailSender)"]
    end

    subgraph Persistence ["Persistence Layer (Spring Data JPA)"]
        USER_REPO["UserRepository"]
        JOB_REPO["JobRepository"]
        APP_REPO["ApplicationRepository"]
        RESUME_REPO["ResumeRepository"]
        ROLE_REPO["RoleRepository"]
    end

    subgraph Database ["Storage Layer"]
        MYSQL[("MySQL Relational Database")]
        UPLOADS["Local Filesystem (/uploads/resumes)"]
    end

    UI --> API_CLIENT
    API_CLIENT --> CORS
    CORS --> FILTER
    FILTER --> UTIL
    FILTER --> Controller
    Controller --> ADVICE
    Controller --> Service
    Service --> EMAIL_SRV
    Service --> Persistence
    Persistence --> MYSQL
    RESUME_CTRL --> UPLOADS
```

---

## 🛡️ 3. The 6 Major Security & Architectural Bugs Solved

Be ready to bring these up when asked: *"What was a challenging bug or security problem you solved?"*

### 1. Privilege Escalation via Registration Payload
* **The Flaw:** The registration endpoint accepted whatever `role` was passed in JSON. Attackers could send `{"role": "ADMIN"}` and get full administrator access.
* **Our Solution:** In `UserService.java`, implemented server-side **Role Whitelisting**. The backend checks:
  ```java
  String roleStr = (request.getRole() != null) ? request.getRole().trim().toUpperCase() : "USER";
  if (!roleStr.equals("USER") && !roleStr.equals("RECRUITER")) {
      roleStr = "USER"; // Default to safe role
  }
  ```
  `ADMIN` accounts can now only be provisioned internally or through database seed scripts.

### 2. Insecure Direct Object References (IDOR)
* **The Flaw:** Endpoints like `PUT /api/profile/{userId}`, `POST /api/applications/apply?userId=X`, and `DELETE /api/jobs/{id}` trusted the client-supplied IDs. Any authenticated user could overwrite someone else's profile, apply on their behalf, or delete another recruiter's job.
* **Our Solution:** Replaced client-supplied trust with server-verified identity via Spring Security's `Authentication.getName()`. Even if an attacker passes another user's ID, the server strictly validates ownership against the authenticated JWT principal.

### 3. Foreign-Key Constraint Crash on Resume Re-upload
* **The Flaw:** When candidates uploaded a new resume, previous resumes were deleted via `resumeRepository.deleteAll(existing)`. Because past `Application` records had foreign keys to those resumes, MySQL threw an `SQLIntegrityConstraintViolationException`.
* **Our Solution:** Preserved historical resume rows in the database, allowing past application snapshots to retain their resume reference while candidates upload updated files.

### 4. Duplicate Applications & Race Conditions
* **The Flaw:** Rapidly clicking "Apply" created dozens of duplicate applications in MySQL for the same user and job.
* **Our Solution:** Enforced duplicate prevention on two tiers:
  1. Service layer check: `applicationRepository.findByUserAndJob(user, job)`
  2. Database layer: `@Table(uniqueConstraints = @UniqueConstraint(name = "uk_user_job", columnNames = {"user_id", "job_id"}))`

### 5. Dangerous CORS Wildcard with Credentials
* **The Flaw:** Setting `allowedOriginPatterns("*")` paired with `allowCredentials(true)` dismantled the browser's Same-Origin Policy (SOP), opening users to credentialed cross-site session hijacking.
* **Our Solution:** Explicitly restricted origins to whitelisted development and production hostnames (`http://localhost:[*]`, `http://127.0.0.1:[*]`).

### 6. Multipart Upload Path Traversal & Secure Streaming
* **The Flaw:** Raw filenames like `../../file.pdf` could escape the uploads directory. Furthermore, tokens were appended to URL query parameters (`?token=...`) for PDF previews, leaking credentials into server access logs and browser histories.
* **Our Solution:** 
  1. Sanitized filenames using `Paths.get().getFileName()` and regex character stripping.
  2. Replaced query string tokens with JavaScript `fetch()` streaming using standard `Authorization: Bearer` headers converted into safe browser Blobs (`URL.createObjectURL(blob)`).

---

## 🎯 4. Top 15 Technical Interview Questions & Answers

### 1. What is the difference between `@AuthenticationPrincipal`, `SecurityContextHolder`, and session storage in Spring Security?
> *"In a stateless JWT architecture, the server does not maintain an HTTP session in memory (`SessionCreationPolicy.STATELESS`). Instead, on every incoming request, our `JwtFilter` parses the Bearer token, validates the HMAC-SHA256 signature, and constructs an `Authentication` token that is placed inside the thread-local `SecurityContextHolder`. Controllers access the authenticated user via the `Authentication` object."*

### 2. How did you store passwords securely?
> *"We use Spring Security's `BCryptPasswordEncoder`. BCrypt is a slow-hashing algorithm based on the Blowfish cipher that incorporates a cryptographic salt automatically into the hash. It protects against rainbow table attacks and brute force through a configurable work factor."*

### 3. What is the N+1 problem in Hibernate, and how did you prevent it?
> *"The N+1 problem happens when loading an entity executes 1 query for the parent records and N additional queries for child relations (e.g. loading 10 jobs and making 10 separate queries for each job's company). We solved this by using JPA `@EntityGraph` or `JOIN FETCH` queries, and adding `@JsonIgnore` on bidirectional relations to prevent cyclical queries and serialization recursion."*

### 4. Why use DTOs instead of exposing JPA Entities directly?
> *"DTOs (Data Transfer Objects) provide strong decoupling between the internal database schema and the public API contract. They prevent mass assignment vulnerabilities, allow fine-grained validation with Jakarta Bean Validation (`@Valid`), and avoid serializing sensitive fields like hashed passwords."*

### 5. How does your Global Exception Handler work?
> *"We use `@RestControllerAdvice` in `ApiExceptionHandler.java`. It acts as an interceptor for all exceptions thrown across `@RestController` classes. For example, when `@Valid` detects missing required fields, it catches `MethodArgumentNotValidException`, formats field error messages, and returns a clean HTTP 400 Bad Request JSON instead of a 500 stack trace."*

### 6. Why did you use MySQL instead of MongoDB for this project?
> *"HireHub relies on strict relational integrity: Users have Roles, Recruiters own Jobs, Candidates upload Resumes, and Applications join Users, Jobs, and Resumes together. MySQL provides ACID guarantees, foreign-key cascade controls, and unique constraints that prevent orphaned records and duplicate applications."*

### 7. What does `@Transactional` do in Spring Boot?
> *"It manages database transaction boundaries. If any unchecked (`RuntimeException`) is thrown during the method execution, Spring automatically triggers a rollback on all database operations performed within that method, ensuring atomicity."*

### 8. What is the difference between `ddl-auto=update` and migration tools like Flyway?
> *"`hibernate.ddl-auto=update` inspects entity annotations and updates the schema on startup. While convenient for prototyping, it is dangerous in production because it never drops deprecated columns, cannot rename columns safely, and does not provide version history. In production, we use Flyway or Liquibase with immutable SQL migration scripts."*

### 9. What is JWT and what are its parts?
> *"JSON Web Token consists of three base64url-encoded parts separated by dots:  
> 1. **Header:** Algorithm and token type (`HS256`, `JWT`).  
> 2. **Payload:** Claims such as subject (`email`), expiration time (`exp`), and custom claims (`role`).  
> 3. **Signature:** Cryptographic signature calculated as `HMACSHA256(base64UrlEncode(header) + '.' + base64UrlEncode(payload), secret)` to ensure tamper-resistance."*

### 10. Can a client modify the role inside a JWT to become an Admin?
> *"No. If the client tampers with any claim in the payload (e.g. changing `USER` to `ADMIN`), the HMAC-SHA256 signature will no longer match the payload when verified with the server's private secret key in `JwtUtil.validateToken()`, and the request will be rejected with HTTP 401 Unauthorized."*

### 11. How does pagination work, and why not use `findAll()`?
> *"Calling `findAll()` loads every record into JVM heap memory. With 50,000 jobs, this causes severe latency and OutOfMemoryErrors (OOM). We implemented Spring Data `Pageable` (`PageRequest.of(page, size, Sort.by("createdAt").descending())`). This translates into SQL `LIMIT ? OFFSET ?`, fetching only the requested slice of rows and returning total page metadata."*

### 12. How do you document and test REST endpoints without Postman?
> *"We integrated **Springdoc OpenAPI 3 (Swagger)**. It dynamically inspects controller annotations and renders an interactive UI at `/swagger-ui.html`. It supports Bearer JWT authentication so recruiters and developers can test protected endpoints directly from the browser."*

---

## ☁️ 5. Cloud Deployment Blueprint (Render + Vercel)

| Component | Recommended Host | Why | How to Configure |
| :--- | :--- | :--- | :--- |
| **MySQL Database** | **Aiven.io** or **Railway.app** (Free tier) | Managed cloud database with public connection URL. | Set database name `hirehub`, copy host/port/password. |
| **Spring Boot Backend** | **Render.com** (Free Web Service) | Supports Java/Docker services with persistent runtime. | Connect GitHub repo, add env vars: `DB_PASSWORD`, `MAIL_PASSWORD`, `JWT_SECRET`. |
| **Frontend (HTML/JS)** | **Vercel** or **Netlify** (Free) | Fast CDN static file hosting. | Deploy `hirehub-frontend/` directory, set `BASE_URL` in `api.js` to your Render URL. |

---

## 📋 6. Resume Bullet Points (Copy & Paste)

```markdown
• Designed and developed HireHub, a full-stack recruitment portal utilizing Java 25, Spring Boot, Spring Security (JJWT), MySQL, and Tailwind CSS.
• Implemented stateless authentication and Role-Based Access Control (RBAC) across Candidate, Recruiter, and Admin portals using BCrypt hashing and custom JWT filter chains.
• Engineered defensive REST APIs utilizing Jakarta Bean Validation and a centralized @RestControllerAdvice exception handler, achieving RFC-compliant error schemas.
• Enforced strict OWASP security standards: eliminated Insecure Direct Object References (IDOR), implemented registration role-whitelisting, and hardened CORS against cross-site session hijacking.
• Implemented Spring Data Pagination (Pageable) with dynamic sorting to optimize database queries and memory allocation across high-volume job listings.
• Integrated Springdoc OpenAPI 3 (Swagger UI) for automated, interactive API documentation and testing with JWT Bearer authentication.
• Designed relational MySQL database schemas with Hibernate ORM, implementing compound unique constraints on (user_id, job_id) to eliminate duplicate applications.
• Built multipart PDF resume streaming with path-traversal sanitization and automated SMTP transactional email notifications for application status updates.
```
