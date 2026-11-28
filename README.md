# AssessIQ

Multi-tenant adaptive quiz / assessment platform.

Teachers create MCQ banks, attach questions to assessments, publish quizzes, and view analytics. Students take adaptive exams (difficulty adjusts after each answer), submit once (no retakes), and review results.

## Stack

- **Frontend:** React 19 + Vite + React Router
- **Backend:** Spring Boot (Java 21), Spring Security JWT, JPA, Flyway
- **Database:** MySQL (`assessiq_db`)

## Prerequisites

- Java 21+
- Maven (or use `./mvnw`)
- Node.js 20+
- MySQL 8+

## Environment

Copy `.env.example` and export values before starting the backend:

```bash
export DB_USERNAME=assessiq_user
export DB_PASSWORD=your_mysql_password
export JWT_SECRET=change-this-to-a-long-secret-at-least-32-chars
```

Create the database and user:

```sql
CREATE DATABASE assessiq_db;
CREATE USER 'assessiq_user'@'localhost' IDENTIFIED BY 'your_mysql_password';
GRANT ALL PRIVILEGES ON assessiq_db.* TO 'assessiq_user'@'localhost';
FLUSH PRIVILEGES;
```

## Run backend

```bash
cd backend
./mvnw spring-boot:run
```

API: `http://localhost:8080`

On first startup, demo data is seeded automatically when the database is empty.

## Run frontend

```bash
cd frontend
npm install
npm run dev
```

App: `http://localhost:5173` (proxies `/api` → `http://localhost:8080`)

## Demo accounts

| Role    | Organization ID | Email             | Password      |
|---------|-----------------|-------------------|---------------|
| Admin   | `1`             | `admin@demo.com`  | `Password123!`|
| Teacher | `1`             | `teacher@demo.com`| `Password123!`|
| Student | `1`             | `student@demo.com`| `Password123!`|

Signup is available at `/signup` for **Teacher** or **Student** (same organization ID).

- **Student** signup: can log in immediately  
- **Teacher** signup: sends an approval request; only after admin approves can they log in  
- **Admin** dashboard (`/admin`) is role-protected — only `ADMIN` accounts can open it  

A published **Demo Adaptive Quiz** with 6 questions (easy/medium/hard) is created for the teacher.

## Core flows

1. **Admin:** login → view teachers, students, assessments, recent attempts  
2. **Teacher:** login → Question Bank → Create Assessment → Manage (attach questions) → Publish → Analytics  
3. **Student:** login → Start / Resume quiz → adaptive questions (options shuffled) → Submit → detailed answer review  
4. **No retake:** after submit, the same assessment cannot be started again  

## Notable APIs

| Method | Path | Notes |
|--------|------|--------|
| POST | `/api/auth/login` | Public |
| POST | `/api/auth/register` | Student self-register |
| GET/POST | `/api/questions` | Teacher question bank |
| GET/POST | `/api/assessments` | List / create |
| POST | `/api/assessments/{id}/questions` | Attach question |
| PATCH | `/api/assessments/{id}/publish` | Publish draft |
| POST | `/api/assessments/{id}/start` | Start or resume attempt |
| GET | `/api/attempts/{id}/next-question` | Adaptive next question |
| POST | `/api/attempts/{id}/answers` | Save answer |
| POST | `/api/attempts/{id}/submit` | Final submit (allowed after timer expiry) |
| GET | `/api/attempts/{id}/result` | Student result + answer review |
| GET | `/api/attempts/mine` | Student attempt history |
| GET | `/api/assessments/{id}/analytics` | Teacher analytics |
| GET | `/api/admin/overview` | Admin org overview |
| POST | `/api/admin/teachers/{id}/approve` | Approve teacher |
| POST | `/api/admin/teachers/{id}/reject` | Reject teacher |
