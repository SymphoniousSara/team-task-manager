# Team Task Manager

A microservices-based task management system with OAuth authentication, real-time notifications, and document sharing.

## Architecture
```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│    User     │────▶│    Task     │────▶│  Document   │
│   Service   │     │   Service   │     │   Service   │
│  (Port 8081)│     │  (Port 8082)│     │  (Port 8083)│
└─────────────┘     └─────────────┘     └─────────────┘
       │                   │                    │
       └───────────────────┴────────────────────┘
                          │
                   ┌──────▼──────┐
                   │ API Gateway │
                   │ (Port 8080) │
                   └──────┬──────┘
                          │
                   ┌──────▼──────┐
                   │   React     │
                   │  Frontend   │
                   │ (Port 3000) │
                   └─────────────┘
```

## Services

### 1. User Service
- Google OAuth authentication
- JWT token generation
- User and team management
- Role-based access control

### 2. Task Service
- Project and task management
- Task assignments
- Status workflow (TODO → IN_PROGRESS → REVIEW → DONE)
- Comments and activity tracking

### 3. Document Service (Coming in Phase 3)
- File upload to AWS S3
- Document metadata
- Access control

## Tech Stack

- **Backend:** Spring Boot 3.2, Java 21
- **Frontend:** React, TypeScript
- **Database:** PostgreSQL
- **Authentication:** OAuth2, JWT
- **Cloud:** AWS (S3, SQS, SES, CloudWatch)
- **Containerization:** Docker
- **API Gateway:** Spring Cloud Gateway

## Getting Started

### Prerequisites

- Java 25
- PostgreSQL 15+
- Node.js 18+ (for frontend)
- Docker (optional)

### Quick Start

1. Clone the repository
```bash
git clone https://github.com/yourusername/team-task-manager.git
cd team-task-manager
```

2. Setup databases
```bash
./infrastructure/scripts/setup-databases.sh
```

3. Start services
```bash
# Option 1: Using Docker Compose
docker-compose up

# Option 2: Manually
cd user-service && ./gradlew bootRun &
cd task-service && ./gradlew bootRun &
cd frontend && npm start &
```

## Project Status

- [x] Phase 1: User Service (Authentication, Users, Teams)
- [x] Phase 2: Task Service (Projects, Tasks, Comments) 
- [ ] Phase 3: Document Service (File management) - Future improvement
- [x] Phase 4: Integration (API Gateway, Frontend) - *In Progress*

## Development

Each service has its own README with detailed setup instructions:
- [User Service](./user-service/README.md)
- [Task Service](./task-service/README.md)

## Architecture Decisions

- **Microservices:** Each service is independent and scalable
- **Database per Service:** Each service has its own PostgreSQL database
- **JWT Authentication:** Stateless authentication across services
- **Event-Driven:** SQS for async communication
- **Monorepo:** All services in one repository for easier development
