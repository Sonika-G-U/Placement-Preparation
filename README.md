# PlacementPrep – Campus Interview Experience Sharing & Preparation Platform

**PlacementPrep** is a full-stack web application built to help engineering students prepare for campus placements using real interview experiences, company-wise round breakdowns, core CS/coding question banks, personal bookmarks, and community feedback.

---

## 1. Tech Stack & Architecture

- **Frontend**: HTML5, CSS3 (modern responsive Navy/White/Light-Blue UI), Vanilla JavaScript (`Fetch API`)
- **Backend**: Java 17, Spring Boot 3.3.5, Spring Web (REST APIs), Spring Data JPA, Spring Security + JWT (BCrypt password hashing)
- **Database**: MySQL 8.0

```text
Browser (HTML/CSS/JS)
   │  HTTP / JSON (Authorization: Bearer <JWT>)
   ▼
Spring Boot REST Controllers (/api/auth, /api/experiences, /api/companies, /api/questions, /api/bookmarks, /api/feedback, /api/admin)
   │
   ▼
Service Layer + Spring Security (BCrypt, Role-Based Access Control: STUDENT / ADMIN)
   │
   ▼
Spring Data JPA Repositories
   │
   ▼
MySQL Database (placementprep_db)
```

---

## 2. Project Structure & File Explanation

```text
placementprep/
├── pom.xml                                  # Maven dependencies (Web, JPA, Security, Validation, MySQL, JJWT)
├── database/
│   ├── schema.sql                           # MySQL DDL script for all 6 tables & foreign keys
│   └── sample_data.sql                      # Optional reference SQL inserts
└── src/main/
    ├── resources/
    │   ├── application.properties           # Server port, MySQL connection, Hibernate, JWT secret
    │   └── static/
    │       ├── index.html                   # Single-page responsive frontend layout & modals
    │       ├── css/styles.css               # Navy, white & light blue design system
    │       └── js/app.js                    # Hash routing, JWT session management, REST API calls
    └── java/com/placementprep/
        ├── PlacementPrepApplication.java    # Spring Boot main entry point
        ├── config/DataInitializer.java      # Auto-seeds demo users, companies, experiences, questions on first run
        ├── model/                           # JPA Entities mapping to MySQL tables
        │   ├── User.java                    # users table (STUDENT / ADMIN)
        │   ├── Company.java                 # companies table
        │   ├── InterviewExperience.java     # interview_experiences table
        │   ├── InterviewQuestion.java       # interview_questions table (7 categories)
        │   ├── Bookmark.java                # bookmarks table (unique user + experience)
        │   ├── Feedback.java                # feedback table (ratings & reviews)
        │   └── enums/                       # Role, Difficulty, FinalResult, QuestionCategory
        ├── repository/                      # Spring Data JPA interfaces & JPQL search queries
        ├── dto/                             # Request & Response Data Transfer Objects + Bean Validation
        ├── exception/                       # Custom exceptions & GlobalExceptionHandler (clean JSON errors)
        ├── security/                        # CustomUserDetailsService, JwtUtil, JwtAuthenticationFilter, SecurityConfig
        ├── service/                         # Business logic for Auth, Dashboard, Experiences, Companies, Questions, Bookmarks, Feedback
        └── controller/                      # REST Controllers exposing /api/** endpoints
```

---

## 3. Database Schema & Relationships

| Table | Primary Key | Foreign Keys & Relationships |
|---|---|---|
| `users` | `id` | One-to-Many with `interview_experiences`, `bookmarks`, `feedback` |
| `companies` | `id` | One-to-Many with `interview_experiences` |
| `interview_experiences` | `id` | `user_id` → `users.id`, `company_id` → `companies.id` |
| `interview_questions` | `id` | `created_by` → `users.id` (nullable) |
| `bookmarks` | `id` | `user_id` → `users.id`, `experience_id` → `interview_experiences.id` (Unique pair) |
| `feedback` | `id` | `user_id` → `users.id`, `experience_id` → `interview_experiences.id` |

---

## 4. Prerequisites & Setup Instructions

### Prerequisites
1. **Java JDK 17 or higher** (verify with `javac -version`)
2. **Apache Maven 3.8+** (verify with `mvn -version`)
3. **MySQL Server 8.0+** running on port `3306`

### Step 1: Configure MySQL
1. Start your MySQL Server service.
2. Open `src/main/resources/application.properties` and update your MySQL credentials if they differ from `root` / `root`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/placementprep_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   spring.datasource.username=root
   spring.datasource.password=YOUR_MYSQL_PASSWORD
   ```
3. *(Optional)* You can also run `database/schema.sql` in MySQL Workbench or CLI:
   ```sql
   SOURCE database/schema.sql;
   ```
   *(Note: `createDatabaseIfNotExist=true` and `spring.jpa.hibernate.ddl-auto=update` will automatically create the database and tables on first startup if you skip this step.)*

### Step 2: Build and Run the Application
From the `placementprep` project root directory, run:
```bash
mvn spring-boot:run
```
Or package and run the JAR:
```bash
mvn clean package
java -jar target/placementprep-1.0.0.jar
```

### Step 3: Open in Browser
Visit:
```text
http://localhost:8080
```
On the first run, `DataInitializer.java` automatically populates sample students, an admin account, 6 companies, 6 detailed interview experiences, 21 question bank items across all 7 subjects, bookmarks, and feedback.

---

## 5. Demo Accounts (For Testing & Evaluation)

| Role | Email | Password |
|---|---|---|
| **Student** | `aarav.sharma@college.edu` | `student123` |
| **Student** | `priya.nair@college.edu` | `student123` |
| **Admin** | `admin@placementprep.com` | `admin123` |

*(You can also click **"Fill Student Demo"** or **"Fill Admin Demo"** on the Login page, or register a brand-new student account.)*

---

## 6. REST API Endpoints Overview

| Module | Method & Endpoint | Access | Description |
|---|---|---|---|
| **Auth** | `POST /api/auth/register` | Public | Register a new student account |
| | `POST /api/auth/login` | Public | Authenticate and receive JWT token |
| | `GET /api/auth/me` | Authenticated | Fetch logged-in student profile |
| | `PUT /api/auth/profile` | Authenticated | Update student profile details |
| **Dashboard** | `GET /api/dashboard/summary` | Public / Auth | Platform counts, companies, recent & bookmarked stories |
| **Companies** | `GET /api/companies` | Public | List/search companies with experience counts |
| **Experiences** | `GET /api/experiences` | Public | Filter by `companyId`, `companyName`, `jobRole`, `difficulty`, `finalResult` |
| | `GET /api/experiences/{id}` | Public | Full interview experience details |
| | `GET /api/experiences/my` | Authenticated | Experiences shared by current user |
| | `POST /api/experiences` | Authenticated | Submit a new interview experience |
| | `DELETE /api/experiences/{id}` | Owner / Admin | Delete an experience |
| **Questions** | `GET /api/questions` | Public | Filter by `category` (`JAVA`, `PYTHON`, `DBMS`, `OS`, `CN`, `DSA`, `HR`), `difficulty`, `keyword` |
| | `GET /api/questions/counts` | Public | Count of questions per category |
| | `POST /api/questions` | Authenticated | Add a question to the Question Bank |
| **Bookmarks** | `GET /api/bookmarks` | Authenticated | View saved interview experiences |
| | `POST /api/bookmarks/toggle/{experienceId}` | Authenticated | Save or unsave an experience |
| **Feedback** | `GET /api/feedback/experience/{id}` | Public | Read reviews for an experience |
| | `POST /api/feedback` | Authenticated | Submit star rating & comment |
| **Admin** | `GET /api/admin/stats` | `ADMIN` only | System metrics |
| | `GET /api/admin/students` | `ADMIN` only | List all registered users |
| | `DELETE /api/admin/experiences/{id}` | `ADMIN` only | Remove inappropriate/spam experience |
| | `POST/PUT/DELETE /api/admin/companies` | `ADMIN` only | Create, edit, or delete companies |
| | `DELETE /api/admin/feedback/{id}` | `ADMIN` only | Moderate spam feedback |
