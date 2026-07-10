# Research Project Tracker — Backend

A Spring Boot REST API for tracking academic research projects, milestones, and documents within an educational institute. Built for the CMJD (Comprehensive Master Java Developer) coursework, Batch 110/111 — Assignment 1: Backend Development with Spring Boot and MySQL.

## Features

- JWT-based authentication (signup & login)
- Role-based access control: `ADMIN`, `PI`, `MEMBER`, `VIEWER`
- CRUD for research projects, milestones, and documents
- Password hashing with BCrypt
- Stateless session management (no server-side sessions)
- Centralized exception handling with proper HTTP status codes

## Tech Stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 3.5.7 |
| Language | Java 21 |
| Database | MySQL |
| ORM | Spring Data JPA / Hibernate |
| Security | Spring Security + JWT |
| Build Tool | Maven |

## Project Structure

```
src/main/java/lk/ijse/cmjd/ResearchTracker/
├─ auth/            # Signup/login controller, JWT provider & filter
├─ config/          # Security config, password encoder, JWT entry point
├─ common/          # Shared DTOs and global exception handling
├─ controller/      # REST controllers (Project, Milestone, Document, User)
├─ document/        # Document entity & repository
├─ milestone/       # Milestone entity & repository
├─ project/         # Project entity, repository, status enum
└─ user/            # User entity, repository, service, role enum
```

## Prerequisites

- Java 21 (JDK)
- MySQL 8.x running locally
- No need to install Maven separately — the project includes the Maven Wrapper (`mvnw` / `mvnw.cmd`)

## Setup & Run

### 1. Create the database

```sql
CREATE DATABASE research_tracker;
```

### 2. Configure your local credentials

Open `src/main/resources/application.properties` and set your own MySQL username/password:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/research_tracker?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password
```

> The `app.jwtSecret` value in this file is a placeholder. Replace it with your own long, random secret before any real deployment — it must be at least 64 characters (512 bits) for HS512 signing.

### 3. Run the application

On Windows:
```powershell
.\mvnw.cmd spring-boot:run
```

On macOS/Linux:
```bash
./mvnw spring-boot:run
```

The API will start on `http://localhost:8080`.

## API Endpoints

### Authentication (`/api/auth`) — public

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/signup` | Register a new user (default role: `MEMBER`) |
| POST | `/api/auth/login` | Authenticate and receive a JWT access token |

### Projects (`/api/projects`) — authenticated

| Method | Endpoint | Description | Restriction |
|---|---|---|---|
| GET | `/api/projects` | List all projects | Any authenticated user |
| GET | `/api/projects/{id}` | View project details | Any authenticated user |
| POST | `/api/projects` | Create a new project | `PI` or `ADMIN` |
| PUT | `/api/projects/{id}` | Update project details | Owner `PI` or `ADMIN` |
| PATCH | `/api/projects/{id}/status` | Update project status | Owner `PI` or `ADMIN` |
| DELETE | `/api/projects/{id}` | Delete a project | `ADMIN` |

### Milestones

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/projects/{id}/milestones` | List milestones for a project |
| POST | `/api/projects/{id}/milestones` | Add a milestone |
| PUT | `/api/milestones/{id}` | Update a milestone |
| DELETE | `/api/milestones/{id}` | Delete a milestone |

### Documents

| Method | Endpoint | Description | Restriction |
|---|---|---|---|
| GET | `/api/projects/{id}/documents` | List project documents | Any authenticated user |
| POST | `/api/projects/{id}/documents` | Upload a new document | Any authenticated user |
| DELETE | `/api/documents/{id}` | Delete a document | `ADMIN` or `PI` |

### Users (`/api/users`) — `ADMIN` only

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/users` | List all users |
| GET | `/api/users/{id}` | View a user profile |
| DELETE | `/api/users/{id}` | Delete a user |

## Example Requests

**Sign up**
```http
POST /api/auth/signup
Content-Type: application/json

{
  "username": "testuser",
  "password": "password123",
  "fullName": "Test User"
}
```

**Log in**
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "testuser",
  "password": "password123"
}
```
Response:
```json
{
  "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
  "tokenType": "Bearer"
}
```

**Call a protected endpoint**
```http
GET /api/projects
Authorization: Bearer eyJhbGciOiJIUzUxMiJ9...
```

## User Roles

| Role | Permissions |
|---|---|
| `ADMIN` | Full access — manage users, projects, milestones, documents |
| `PI` | Manage own projects and associated members |
| `MEMBER` | Create/update milestones, upload documents |
| `VIEWER` | Read-only access to public project data |

## Entities

- **User** — id, username, password (hashed), fullName, role, createdAt
- **Project** — id, title, summary, status, principal investigator, tags, startDate, endDate, timestamps
- **Milestone** — id, project, title, description, dueDate, isCompleted, createdBy
- **Document** — id, project, title, description, urlOrPath, uploadedBy, uploadedAt

## Notes

This is a coursework submission for CMJD Batch 110/111. Contributions/PRs aren't expected, but feel free to open an issue if you spot a bug.
