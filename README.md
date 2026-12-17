# TaskFlow — Role-Based Task & Project Management REST API

A production-ready backend REST API built with **Spring Boot 4**, **Spring Security (JWT)**, and **MySQL**. Designed to demonstrate layered backend architecture, stateless authentication, role-based access control (`ADMIN` vs. `MEMBER`), input validation, pagination, and centralized exception handling.

---

## Key Features

- **Stateless JWT Authentication:** User registration and login with `BCrypt` password hashing and 24-hour signed JSON Web Tokens (`HS256`).
- **Role-Based Access Control (RBAC):** Method-level security (`@PreAuthorize`) separating `ROLE_ADMIN` (create/manage projects, assign/delete tasks) from `ROLE_MEMBER` (view assigned tasks, update task workflow status).
- **Relational Data Modeling:** Normalized MySQL schema (`users`, `projects`, `tasks`) with lazy-loaded relationships and automatic cascading cleanup.
- **Pagination & Filtering:** Paginated project and task endpoints with status filtering (`TODO`, `IN_PROGRESS`, `DONE`) and sorting.
- **Centralized Error Handling:** `@RestControllerAdvice` returning consistent, structured JSON error responses for validation failures, unauthorized actions, and missing resources.
- **Interactive API Documentation:** Integrated **Swagger UI (OpenAPI 3)** with Bearer token authorization support.
- **Containerized Deployment:** Multi-stage `Dockerfile` and `docker-compose.yml` for one-command setup with MySQL 8.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language & Framework** | Java 21, Spring Boot 4.2.0 |
| **Security** | Spring Security, JJWT (`0.13.0`), BCrypt |
| **Database & ORM** | MySQL 8.0, Spring Data JPA, Hibernate |
| **Validation & Docs** | Jakarta Bean Validation, Springdoc OpenAPI (Swagger UI) |
| **Build & Container** | Maven, Docker, Docker Compose |

---

## Architecture & Request Flow

```text
Client (Swagger UI / Postman / Frontend)
   │
   ▼  HTTP Request + Header ("Authorization: Bearer <JWT>")
┌──────────────────────────────────────────────────────────┐
│ 1. Security Filter (JwtAuthenticationFilter)             │
│    - Validates JWT signature & expiration                │
│    - Populates SecurityContext with User & Role          │
└──────────────────────────┬───────────────────────────────┘
                           ▼
┌──────────────────────────────────────────────────────────┐
│ 2. Controller Layer (@RestController)                    │
│    - Validates DTOs (@Valid) & checks @PreAuthorize      │
└──────────────────────────┬───────────────────────────────┘
                           ▼
┌──────────────────────────────────────────────────────────┐
│ 3. Service Layer (@Service)                              │
│    - Enforces ownership & business rules                 │
│    - Maps Entities <-> Immutable Java Record DTOs        │
└──────────────────────────┬───────────────────────────────┘
                           ▼
┌──────────────────────────────────────────────────────────┐
│ 4. Repository Layer (Spring Data JPA)                    │
│    - Executes paginated queries against MySQL            │
└──────────────────────────────────────────────────────────┘
```

---

## Database Schema (ERD)

- **`users`**: `id` (PK), `name`, `email` (Unique), `password` (BCrypt), `role` (`ROLE_ADMIN` | `ROLE_MEMBER`)
- **`projects`**: `id` (PK), `name`, `description`, `owner_id` (FK → `users.id`), `created_at`
- **`tasks`**: `id` (PK), `title`, `description`, `status` (`TODO` | `IN_PROGRESS` | `DONE`), `priority` (`LOW` | `MEDIUM` | `HIGH`), `due_date`, `project_id` (FK → `projects.id`), `assigned_to_id` (FK → `users.id`), `created_at`

---

## API Endpoints

### Authentication (Public)

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Register a new user (`ROLE_ADMIN` or `ROLE_MEMBER`) and return a JWT |
| `POST` | `/api/auth/login` | Authenticate credentials and return a JWT |

### Projects (Authenticated)

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/projects` | `ADMIN` | Create a new project workspace |
| `GET` | `/api/projects` | `ADMIN`, `MEMBER` | List all projects (paginated) |
| `GET` | `/api/projects/{id}` | `ADMIN`, `MEMBER` | Get project details by ID |
| `PUT` | `/api/projects/{id}` | `ADMIN` (Owner) | Update project name or description |
| `DELETE` | `/api/projects/{id}` | `ADMIN` (Owner) | Delete a project and its tasks |

### Tasks (Authenticated)

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/projects/{projectId}/tasks` | `ADMIN` | Create a task and assign it to a member |
| `GET` | `/api/projects/{projectId}/tasks` | `ADMIN`, `MEMBER` | List project tasks (supports `?status=TODO` filter & pagination) |
| `GET` | `/api/tasks/my-tasks` | `ADMIN`, `MEMBER` | Get tasks assigned to the logged-in user |
| `PATCH` | `/api/tasks/{taskId}/status` | `ADMIN` or Assignee | Update task status (`TODO` → `IN_PROGRESS` → `DONE`) |
| `DELETE` | `/api/tasks/{taskId}` | `ADMIN` | Delete a task |

---

## Getting Started

### Option 1: Run with Docker Compose (Recommended)
1. Clone the repository:
   ```bash
   git clone https://github.com/RajeshRajendran1409/project-management-api.git
   cd project-management-api
   ```
2. Update `JWT_SECRET_KEY` in `docker-compose.yml` with a 256-bit Base64 key, then start the stack:
   ```bash
   docker-compose up --build
   ```

### Option 2: Run Locally (Maven + MySQL)
1. Ensure **Java 21** and **MySQL 8** are running locally.
2. Set environment variables (or configure `src/main/resources/application.properties`):
   ```bash
   export DB_URL="jdbc:mysql://localhost:3306/project_management?createDatabaseIfNotExist=true"
   export DB_USERNAME="root"
   export DB_PASSWORD="your_password"
   export JWT_SECRET_KEY="your_256_bit_base64_secret_key"
   ```
3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```

---

## Testing the API via Swagger UI

1. Open **`http://localhost:8080/swagger-ui.html`** in your browser.
2. Call `POST /api/auth/register` to create an `ADMIN` account and copy the returned `token`.
3. Click the **Authorize** button at the top-right of Swagger UI, paste your token, and click **Authorize**.
4. Test creating projects, assigning tasks, and switching to a `MEMBER` token to verify role restrictions.

---

## Future Improvements
- Refresh token rotation and logout token blacklisting with Redis
- Unit and integration test suite using JUnit 5, Mockito, and Testcontainers
- Email notifications for approaching task deadlines
