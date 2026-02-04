# Task Manager API

A production-ready Task Management REST API with JWT authentication, RBAC, WebSocket notifications and project/task management capabilities.

## Tech Stack

- **Language**: Java 21
- **Framework**: Spring Boot 4.0.2
- **Build Tool**: Gradle (Kotlin DSL)
- **Database**: PostgreSQL 17
- **Security**: Spring Security with JWT
- **Real-time**: Spring WebSocket with STOMP
- **Documentation**: SpringDoc OpenAPI (Swagger)
- **ORM**: Spring Data JPA / Hibernate
- **Mapping**: MapStruct
- **Validation**: Bean Validation
- **Testing**: JUnit 5, Mockito

## Features

### User Management
- User registration and login with JWT
- Refresh token support
- Role-based access control (ADMIN, MANAGER, MEMBER)
- User profile management

### Project Management
- Create, read, update, delete projects
- Add/remove project members
- Project ownership management

### Task Management
- Create tasks within projects
- Task attributes: title, description, priority, status, due date, assignee
- Filter and search tasks by status, priority, assignee, and due date
- Task comments and activity history

### Real-time Features
- WebSocket integration for real-time task updates
- Live notifications for task assignments, updates, and comments
- Online user presence indicators

### Notifications
- In-app notification system with read/unread status
- Email notifications for task assignments
- Deadline reminders

## Project Structure

```
src/main/java/com/portfolio/taskmanagerapi/
├── config/          # Configuration classes
├── controller/      # REST controllers
├── dto/             # DTO classes
│   ├── request/     # Request DTOs
│   └── response/    # Response DTOs
├── entity/          # JPA entities
│   └── enums/       # Enum types
├── exception/       # Custom exceptions
├── mapper/          # MapStruct mappers
├── repository/      # Spring Data repositories
├── scheduler/       # Scheduled tasks
├── security/        # Security components
├── service/         # Service components
│   └── impl/        # Service implementations
└── websocket/       # WebSocket components
    └── impl/        # WebSocket implementations
```

## API Documentation

### Authentication Endpoints

#### Register
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123",
    "firstName": "Fakhri",
    "lastName": "Gezalov"
  }'
```

#### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123"
  }'
```

#### Refresh Token
```bash
curl -X POST http://localhost:8080/api/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "your-refresh-token"
  }'
```

### Project Endpoints

#### Create Project
```bash
curl -X POST http://localhost:8080/api/projects \
  -H "Authorization: Bearer your-access-token" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "My Project",
    "description": "Project description"
  }'
```

#### Get Projects
```bash
curl -X GET "http://localhost:8080/api/projects?page=0&size=20" \
  -H "Authorization: Bearer your-access-token"
```

### Task Endpoints

#### Create Task
```bash
curl -X POST http://localhost:8080/api/projects/{projectId}/tasks \
  -H "Authorization: Bearer your-access-token" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Implement feature",
    "description": "Feature description",
    "priority": "HIGH",
    "status": "TODO",
    "dueDate": "2026-02-15"
  }'
```

#### Get Tasks with Filters
```bash
curl -X GET "http://localhost:8080/api/projects/{projectId}/tasks?status=TODO&priority=HIGH" \
  -H "Authorization: Bearer your-access-token"
```

#### Assign Task
```bash
curl -X PUT http://localhost:8080/api/projects/{projectId}/tasks/{taskId}/assign \
  -H "Authorization: Bearer your-access-token" \
  -H "Content-Type: application/json" \
  -d '{
    "assigneeId": "user-uuid"
  }'
```

### Comment Endpoints

#### Add Comment
```bash
curl -X POST http://localhost:8080/api/tasks/{taskId}/comments \
  -H "Authorization: Bearer your-access-token" \
  -H "Content-Type: application/json" \
  -d '{
    "content": "This is a comment"
  }'
```

### WebSocket Connection

Connect to WebSocket at `ws://localhost:8080/ws` with STOMP protocol.

**Subscribe to notifications:**
```javascript
stompClient.subscribe('/user/queue/notifications', function(message) {
    console.log('Notification:', JSON.parse(message.body));
});
```

**Subscribe to project updates:**
```javascript
stompClient.subscribe('/topic/project/{projectId}', function(message) {
    console.log('Project update:', JSON.parse(message.body));
});
```
