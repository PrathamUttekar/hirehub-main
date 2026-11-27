# 🚀 HireHub

> A Modern Full-Stack Recruitment and Job Board Platform.

HireHub is a robust, full-stack web application designed to bridge the gap between job seekers (candidates) and employers (recruiters). Featuring distinct dashboards, secure JWT-based authentication, interactive job search, resume upload support, and automatic transactional email notifications, HireHub simplifies the hiring process.

---

## 🛠️ Technology Stack

| Layer | Technology | Description |
| :--- | :--- | :--- |
| **Backend** | **Java 25 (LTS)** | Platform programming language |
| **Framework** | **Spring Boot 4.0.x** | Enterprise-grade REST APIs, MVC, Security, and JPA |
| **Security** | **Spring Security & JWT** | Token-based stateless authentication & role authorization |
| **Database** | **MySQL** | Relational database management system |
| **Persistence** | **Spring Data JPA / Hibernate** | Object-Relational Mapping (ORM) |
| **Frontend** | **HTML5, CSS3, JavaScript** | Premium, responsive vanilla user interface |
| **Mailing** | **JavaMailSender** | Automatic SMTP transactional emails (registration, notifications) |
| **Utilities** | **Lombok** | Boilerplate code reduction |

---

## ✨ Key Features

### 👤 User Roles
1. **Candidate**:
   - Setup a detailed professional profile (experience, education, skills).
   - Search and filter jobs by category, title, or location.
   - Upload resume files (supports PDFs up to 5MB).
   - Track application statuses in real-time on a dedicated dashboard.
2. **Recruiter**:
   - Manage company information.
   - Post new jobs with category tags and detailed requirements.
   - View list of applicants for posted jobs.
   - Download submitted resumes and update application statuses (e.g., *Applied*, *Reviewed*, *Shortlisted*, *Rejected*).
3. **Admin** (Optional):
   - Access overall platform statistics and manage users/jobs.

### 🔒 Security & Performance
- **Stateless Authentication**: Login issues a secure JSON Web Token (JWT) cached client-side for authenticated API requests.
- **Role-Based Access Control (RBAC)**: Specific endpoints are restricted to authorized roles (`ROLE_CANDIDATE`, `ROLE_RECRUITER`, `ROLE_ADMIN`).
- **File Upload Limits**: Configured up to 5MB for resumes (Spring Boot limits adjusted to prevent gateway crashes).
- **Auto Database Updates**: Hibernate DDL configured to `update` to keep database schema synchronized seamlessly.

---

## 📁 Project Structure

```text
hirehub/
├── .gitignore                      # Git exclusion rules
├── mvnw / mvnw.cmd                 # Maven wrapper scripts
├── pom.xml                         # Maven project dependencies
├── server_log.txt                  # Local server runtime logs (ignored by git)
├── uploads/                        # Local directory for candidate resumes (ignored by git)
│
├── hirehub-frontend/               # Vanilla Frontend Application
│   ├── index.html                  # Landing Page
│   ├── login.html / register.html  # Authentication Pages
│   ├── dashboard.html              # Candidate Portal
│   ├── recruiter-dashboard.html    # Recruiter Portal
│   ├── admin-dashboard.html        # Administrator Portal
│   ├── profile-setup.html          # Candidate profile config
│   ├── css/                        # Custom stylesheets
│   └── js/                         # Frontend application logic & API integrations
│
└── src/                            # Spring Boot Java Backend Source
    ├── main/
    │   ├── java/com/hirehub/hirehub/
    │   │   ├── config/             # App & CORS configurations
    │   │   ├── controller/         # REST API Controllers (Auth, Jobs, Profiles, Resumes)
    │   │   ├── dto/                # Request & Response Data Transfer Objects
    │   │   ├── entity/             # JPA/Database Entities (User, Job, Application, etc.)
    │   │   ├── repository/         # Database Access Layer (JPA interfaces)
    │   │   ├── security/           # JWT Security filters and configurations
    │   │   └── service/            # Core business logic implementations
    │   └── resources/
    │       ├── application.properties # Main application configurations
    │       └── static/ / templates/   # Static files and page templates
    └── test/                       # Unit and integration tests
```

---

## 🚀 Getting Started

### Prerequisites
Make sure you have the following installed on your machine:
- **Java JDK 25** or higher
- **Maven** (optional, maven wrapper `mvnw` is included)
- **MySQL Database Server**
- **Web Browser** (Chrome, Firefox, Edge, etc.)

---

### Step 1: Database Configuration
1. Open your MySQL client and create a database named `hirehub`:
   ```sql
   CREATE DATABASE hirehub;
   ```
2. Open application.properties and update the database credentials to match your local installation:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/hirehub
   spring.datasource.username=YOUR_MYSQL_USERNAME
   spring.datasource.password=YOUR_MYSQL_PASSWORD
   ```

---

### Step 2: Email & Security Setup
To enable automatic emails (like candidate registration confirmations), configure your SMTP credentials:
```properties
spring.mail.username=YOUR_GMAIL_ADDRESS@gmail.com
spring.mail.password=YOUR_GMAIL_APP_PASSWORD
```
> ⚠️ **Note**: If using Gmail, you must generate an **App Password** from your Google Account settings. Regular passwords will be blocked.

To secure JSON Web Tokens, modify the JWT signing key:
```properties
jwt.secret=your-custom-very-long-and-secure-random-jwt-signing-key
```

---

### Step 3: Run the Backend Server
Use the Maven wrapper to build and run the Spring Boot application:

- **Windows**:
  ```powershell
  ./mvnw.cmd clean spring-boot:run
  ```
- **Linux / macOS**:
  ```bash
  chmod +x mvnw
  ./mvnw clean spring-boot:run
  ```
The backend server will spin up on `http://localhost:8080`.

---

### Step 4: Run the Frontend
Since the frontend comprises standard HTML5/CSS/JavaScript, you have two options to run it:

#### Option A: Live Server (Recommended)
Host it using a simple local web server to avoid CORS (Cross-Origin Resource Sharing) browser restrictions:
- **VS Code**: Install the **Live Server** extension, right-click `index.html` inside `hirehub-frontend/`, and select **Open with Live Server**.
- **Python**: Run `python -m http.server 5500` inside `hirehub-frontend/` and visit `http://localhost:5500`.

#### Option B: Direct File System
You can open `hirehub-frontend/index.html` directly in your browser. (Note: some API calls might require a web server due to strict browser CORS headers).

---

## 🔒 Security Best Practice Warning (For Git Uploads)

Do **NOT** commit your actual Gmail App Password, DB Passwords, or production JWT secret keys to your public Git repository. Before pushing to GitHub/GitLab:
1. Replace real credentials in application.properties with placeholder strings or use **Environment Variables**:
   ```properties
   spring.datasource.password=${DB_PASSWORD:default_pass}
   spring.mail.password=${MAIL_PASSWORD:default_mail_pass}
   jwt.secret=${JWT_SECRET:default_jwt_secret}
   ```
2. Set these environment variables on your server or IDE when running the project.

---

## 📝 License
This project is licensed under the MIT License - see the LICENSE file for details.
