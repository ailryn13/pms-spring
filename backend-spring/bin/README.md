# CampusConnect - Spring Boot Backend

Multi-tenant SaaS Placement Management System backend built with **Spring Boot 3.4.1** and **Java 21 LTS**.

## Tech Stack (Production-Grade, PRD-Compliant)

| Technology | Version | Purpose |
|------------|---------|---------|
| **Java** | 21 LTS | Runtime (Latest LTS as per PRD) |
| **Spring Boot** | 3.4.1 | Framework |
| **Spring Security** | 6.x | Authentication & Authorization |
| **PostgreSQL** | 15+ | Database |
| **JJWT** | 0.12.6 | JWT Authentication |
| **AWS SDK v2** | 2.29.51 | S3 File Storage |
| **Apache PDFBox** | 3.0.3 | Resume PDF Parsing (ATS) |
| **Springdoc OpenAPI** | 2.7.0 | API Documentation |
| **Testcontainers** | 1.19.8 | Integration Testing |
| **Micrometer** | Built-in | Metrics & Prometheus |

## Prerequisites

- Java 21 LTS or higher
- Maven 3.9+
- PostgreSQL 15+
- AWS S3 bucket (for file uploads)

## Getting Started

### 1. Clone and Navigate

```bash
cd backend-spring
```

### 2. Configure Environment

Copy the example environment file and configure:

```bash
cp src/main/resources/application.yml src/main/resources/application-local.yml
```

Update the following in `application-local.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/placement_db
    username: your_username
    password: your_password

jwt:
  secret: your-256-bit-secret-key

aws:
  s3:
    bucket: your-bucket-name
    access-key: your-access-key
    secret-key: your-secret-key
```

### 3. Build and Run

```bash
# Build
mvn clean package -DskipTests

# Run
mvn spring-boot:run -Dspring-boot.run.profiles=local

# Or run the JAR directly
java -jar target/placement-management-system-1.0.0.jar --spring.profiles.active=local
```

### 4. Access the Application

- **API Base URL**: http://localhost:8080/api
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/v3/api-docs

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register a new student
- `POST /api/auth/login` - Login
- `POST /api/auth/refresh` - Refresh token

### Student
- `GET /api/student/profile` - Get profile
- `PUT /api/student/profile` - Update profile
- `POST /api/student/upload-url` - Get S3 presigned upload URL
- `PUT /api/student/photo` - Update photo URL
- `PUT /api/student/resume` - Update resume URL

### Jobs
- `GET /api/jobs` - List all open jobs
- `GET /api/jobs/{id}` - Get job details
- `GET /api/jobs/eligible` - Get eligible jobs for student
- `POST /api/jobs` - Create job (Admin)
- `PUT /api/jobs/{id}/status` - Update job status (Admin)

### Applications
- `POST /api/applications/apply/{jobId}` - Apply for a job
- `GET /api/applications/my-applications` - Get student's applications
- `GET /api/applications/job/{jobId}` - Get job applications (Admin)
- `PUT /api/applications/{id}/status` - Update application status (Admin)

### Admin/Moderator
- `GET /api/admin/queue` - Get verification queue
- `POST /api/admin/verify` - Verify/reject student
- `GET /api/admin/analytics` - Get placement analytics

### Notifications
- `GET /api/notifications` - Get user notifications
- `GET /api/notifications/unread-count` - Get unread count
- `PUT /api/notifications/{id}/read` - Mark as read
- `PUT /api/notifications/read-all` - Mark all as read

## Docker

Build and run with Docker:

```bash
# Build image
docker build -t placement-spring-backend .

# Run container
docker run -p 8080:8080 \
  -e DATABASE_URL=jdbc:postgresql://host:5432/placement_db \
  -e DATABASE_USERNAME=postgres \
  -e DATABASE_PASSWORD=password \
  -e JWT_SECRET=your-secret-key \
  placement-spring-backend
```

## Project Structure

```
src/main/java/com/placement/
├── PlacementApplication.java    # Main application
├── config/                      # Configuration classes
├── controller/                  # REST controllers
├── dto/                         # Data transfer objects
│   ├── request/
│   └── response/
├── exception/                   # Exception handling
├── model/                       # JPA entities
├── repository/                  # JPA repositories
├── security/                    # Security configuration
└── service/                     # Business logic
```

## Testing

```bash
# Run tests
mvn test

# Run with coverage
mvn test jacoco:report
```

## License

This project is licensed under the MIT License.
