# Task Service

Task management microservice for the Team Task Manager application. Handles projects, tasks, and comments with team collaboration features.

## 🚀 Features

- **Project Management**: Create, update, and track projects for teams
- **Task Management**: Comprehensive task lifecycle with status transitions
- **Comments**: Collaborative commenting on tasks
- **Team Integration**: Integrates with User Service for authentication and team management
- **Status Workflow**: Enforced task status transitions (TODO → IN_PROGRESS → REVIEW → DONE)
- **Priority Management**: Task prioritization (LOW, MEDIUM, HIGH, URGENT)
- **Overdue Detection**: Automatic tracking of overdue tasks

## 🛠️ Tech Stack

- **Java 25**
- **Spring Boot 4.0.1**
- **Spring Security** (JWT authentication)
- **Spring Data JPA** (with Hibernate)
- **PostgreSQL** (database)
- **Flyway** (database migrations)
- **MapStruct** (object mapping)
- **Lombok** (boilerplate reduction)
- **OpenFeign** (microservice communication)

## 📋 Prerequisites

- Java 25 or higher
- PostgreSQL 14+
- Gradle 9.2.1+
- User Service running on port 8081

## 🔧 Configuration

### Database Setup

1. Create PostgreSQL database:
```sql
CREATE DATABASE task_service_db;
```

2. Update `application.yml` if needed:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/task_service_db
    username: postgres
    password: postgres
```

### JWT Configuration

Ensure JWT secret matches User Service:
```yaml
jwt:
  secret: 404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970
```

## 🚀 Running the Application

### Build
```bash
./gradlew clean build
```

### Run
```bash
./gradlew bootRun
```

The service will start on **http://localhost:8082**

### Verify
```bash
curl http://localhost:8082/actuator/health
```

Expected response:
```json
{
  "status": "UP"
}
```

## 📡 API Endpoints

### Projects

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/projects` | Create project |
| GET | `/api/projects/{id}` | Get project |
| GET | `/api/projects?teamId={id}` | List team projects |
| GET | `/api/projects/active?teamId={id}` | List active projects |
| GET | `/api/projects/{id}/statistics` | Get project statistics |
| PUT | `/api/projects/{id}` | Update project |
| DELETE | `/api/projects/{id}` | Delete project |

### Tasks

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/tasks` | Create task |
| GET | `/api/tasks/{id}` | Get task |
| GET | `/api/tasks?projectId={id}` | List project tasks |
| GET | `/api/tasks?assigneeId={id}` | List user tasks |
| GET | `/api/tasks/my-tasks` | Get my tasks |
| GET | `/api/tasks/high-priority` | Get high priority tasks |
| GET | `/api/tasks/overdue` | Get overdue tasks |
| PUT | `/api/tasks/{id}` | Update task |
| PATCH | `/api/tasks/{id}/status` | Change status |
| PATCH | `/api/tasks/{id}/assign` | Assign task |
| PATCH | `/api/tasks/{id}/unassign` | Unassign task |
| DELETE | `/api/tasks/{id}` | Delete task |

### Comments

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/tasks/{taskId}/comments` | Add comment |
| GET | `/api/tasks/{taskId}/comments` | List comments |
| GET | `/api/comments/{id}` | Get comment |
| PUT | `/api/comments/{id}` | Update comment |
| DELETE | `/api/comments/{id}` | Delete comment |

## 🔐 Authentication

All endpoints (except `/actuator/**`) require JWT authentication.

Include JWT token in request headers:
```
Authorization: Bearer <your-jwt-token>
```

The `X-User-Id` header is automatically extracted from the JWT token.

## 📊 Database Schema

### Projects
- id, name, description
- team_id, created_by
- status (ACTIVE, ARCHIVED, COMPLETED)
- timestamps

### Tasks
- id, project_id, title, description
- assignee_id, created_by
- status (TODO, IN_PROGRESS, REVIEW, DONE)
- priority (LOW, MEDIUM, HIGH, URGENT)
- due_date, timestamps

### Comments
- id, task_id, user_id
- content, created_at

## 🧪 Testing

Run all tests:
```bash
./gradlew test
```

Run specific test class:
```bash
./gradlew test --tests ProjectServiceTest
```

## 🏗️ Architecture
```
┌─────────────────┐
│  Controllers    │  ← REST endpoints
└────────┬────────┘
         │
┌────────▼────────┐
│   Services      │  ← Business logic
└────────┬────────┘
         │
┌────────▼────────┐
│  Repositories   │  ← Database access
└────────┬────────┘
         │
┌────────▼────────┐
│   PostgreSQL    │  ← Data storage
└─────────────────┘
```

### Microservice Communication
```
Task Service ──[Feign]──> User Service
  (Port 8082)              (Port 8081)
```

## 📝 Business Rules

### Task Status Transitions
- TODO → IN_PROGRESS
- IN_PROGRESS → REVIEW or TODO
- REVIEW → DONE or IN_PROGRESS
- DONE → REVIEW

### Constraints
- Tasks must have assignee if status is IN_PROGRESS
- Only team members can create/edit tasks
- Only task/project creator can delete

## 🐛 Troubleshooting

### Port Already in Use
```bash
lsof -ti:8082 | xargs kill -9
```

### Database Connection Failed
Check PostgreSQL is running:
```bash
psql -U postgres -c "SELECT 1"
```

### JWT Validation Failed
Ensure JWT secret matches User Service configuration.

## 📦 Build Artifacts

Build produces:
- `build/libs/task-service-0.0.1-SNAPSHOT.jar` - Executable JAR

## 🚢 Deployment

### Docker (Future)
```dockerfile
FROM eclipse-temurin:25-jre
COPY build/libs/*.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## 👥 Development Team

Developed as part of the Team Task Manager microservices project.

## 📄 License

Internal project

---

**Last Updated:** December 2025
```
