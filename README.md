# Employee Leave Management System

A Spring Boot-based REST API for managing employee leave requests with role-based access control, pagination, and comprehensive validation.

## 📋 Table of Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Setup & Installation](#setup--installation)
- [Configuration](#configuration)
- [API Documentation](#api-documentation)
- [Authentication](#authentication)
- [Testing](#testing)
- [Project Structure](#project-structure)
- [Future Enhancements](#future-enhancements)

---

## ✨ Features

- **Employee Management**: CRUD operations for employee records
- **Leave Request Management**: Create, update, delete, approve, and reject leave requests
- **Role-Based Access Control**: Admin and User roles with different permissions
- **Pagination Support**: Efficient handling of large datasets
- **Business Logic Validation**: Prevents overlapping leaves and invalid date ranges
- **Audit Trail**: Automatic tracking of creation and modification timestamps
- **Input Validation**: Comprehensive field-level validation with meaningful error messages
- **RESTful API**: Well-structured endpoints following REST conventions
- **Error Handling**: Centralized exception handling with standardized error responses

---

## 🛠 Technology Stack

- **Java 17+**
- **Spring Boot 3.x**
- **Spring Data JPA** - Database abstraction
- **Spring Security** - Authentication and authorization
- **H2 Database** - In-memory database (development)
- **Lombok** - Reduce boilerplate code
- **Maven** - Build tool and dependency management
- **Validation API (Jakarta)** - Input validation

---

## 📋 Prerequisites

- Java Development Kit (JDK) 17 or higher
- Maven 3.6+
- Git
- IDE (IntelliJ IDEA, Eclipse, or VS Code recommended)

---

## 🚀 Setup & Installation

### 1. Clone the Repository

```bash
git clone <repository-url>
cd employeeleavemanagement
```

### 2. Build the Project

```bash
mvn clean install
```

### 3. Run the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 4. Verify Installation

```bash
curl http://localhost:8080/api/info
```

Expected response:
```json
{
  "application": "employee-leave-management",
  "version": "1.0.0",
  "timestamp": "2026-05-14T20:53:07",
  "status": "UP",
  "server": {
    "port": "8080"
  }
}
```

---

## ⚙️ Configuration

### Environment Variables

The application supports environment variable configuration for security credentials:

```bash
export SECURITY_USER_NAME=admin
export SECURITY_USER_PASSWORD=admin123
```

### Default Credentials

| Role   | Username | Password  | Access Level                    |
|--------|----------|-----------|---------------------------------|
| Admin  | admin    | admin123  | Full access (employees + leaves)|
| User   | user     | user123   | Leave requests only             |

### Application Properties

Key configuration in `src/main/resources/application.properties`:

```properties
# Server Configuration
server.port=8080

# Security Configuration (use environment variables in production)
spring.security.user.name=${SECURITY_USER_NAME:admin}
spring.security.user.password=${SECURITY_USER_PASSWORD:password}

# H2 Console (Development Only)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

---

## 📚 API Documentation

### Base URL

```
http://localhost:8080/api
```

### Authentication

All endpoints require Basic Authentication. Include credentials in each request:

```bash
curl -u username:password http://localhost:8080/api/...
```

---

### Application Info

#### Get Application Information

```bash
curl http://localhost:8080/api/info
```

**Response:**
```json
{
  "application": "employee-leave-management",
  "version": "1.0.0",
  "timestamp": "2026-05-14T20:53:07",
  "status": "UP",
  "server": {
    "port": "8080"
  }
}
```

---

### Employee Management Endpoints

**Base Path:** `/api/leave-management/employees`

**Required Role:** `ADMIN`

#### 1. Create Employee

```bash
curl -X POST http://localhost:8080/api/leave-management/employees \
  -u admin:admin123 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john.doe@example.com",
    "department": "Engineering"
  }'
```

**Response (200 OK):**
```json
{
  "id": 1,
  "name": "John Doe",
  "email": "john.doe@example.com",
  "department": "Engineering",
  "createdAt": "2026-05-14T20:53:07",
  "updatedAt": "2026-05-14T20:53:07"
}
```

#### 2. Get All Employees (Paginated)

```bash
# Default pagination (page 0, size 10, sorted by id ascending)
curl http://localhost:8080/api/leave-management/employees \
  -u admin:admin123

# Custom pagination
curl "http://localhost:8080/api/leave-management/employees?page=1&size=20&sortBy=name&sortDir=desc" \
  -u admin:admin123
```

**Query Parameters:**
- `page` (optional): Page number, default: 0
- `size` (optional): Page size, default: 10
- `sortBy` (optional): Sort field, default: "id"
- `sortDir` (optional): Sort direction (asc/desc), default: "asc"

**Response (200 OK):**
```json
{
  "content": [
    {
      "id": 1,
      "name": "John Doe",
      "email": "john.doe@example.com",
      "department": "Engineering",
      "createdAt": "2026-05-14T20:53:07",
      "updatedAt": "2026-05-14T20:53:07"
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1,
  "last": true
}
```

#### 3. Get Employee by ID

```bash
curl http://localhost:8080/api/leave-management/employees/1 \
  -u admin:admin123
```

**Response (200 OK):**
```json
{
  "id": 1,
  "name": "John Doe",
  "email": "john.doe@example.com",
  "department": "Engineering",
  "createdAt": "2026-05-14T20:53:07",
  "updatedAt": "2026-05-14T20:53:07"
}
```

**Response (404 Not Found):**
```json
{
  "timestamp": "2026-05-14T20:53:07",
  "status": 404,
  "error": "Not Found",
  "message": "Employee not found with id: 999",
  "path": "/api/leave-management/employees/999"
}
```

#### 4. Update Employee

```bash
curl -X PUT http://localhost:8080/api/leave-management/employees/1 \
  -u admin:admin123 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Updated",
    "email": "john.updated@example.com",
    "department": "Senior Engineering"
  }'
```

---

### Leave Request Endpoints

**Base Path:** `/api/leave-requests`

**Required Role:** `ADMIN` or `USER`

#### 1. Create Leave Request

```bash
curl -X POST http://localhost:8080/api/leave-requests/employees/1 \
  -u user:user123 \
  -H "Content-Type: application/json" \
  -d '{
    "reason": "Annual vacation with family",
    "startDate": "2026-06-01",
    "endDate": "2026-06-10"
  }'
```

**Response (200 OK):**
```json
{
  "id": 1,
  "reason": "Annual vacation with family",
  "startDate": "2026-06-01",
  "endDate": "2026-06-10",
  "status": "PENDING",
  "employeeId": 1,
  "employeeName": "John Doe",
  "employeeDepartment": "Engineering",
  "createdAt": "2026-05-14T20:53:07",
  "updatedAt": "2026-05-14T20:53:07"
}
```

**Validation Errors (400 Bad Request):**
```json
{
  "startDate": "Start date must be today or in the future",
  "reason": "Reason must be between 5 and 500 characters"
}
```

#### 2. Get All Leave Requests (Paginated)

```bash
# Default pagination
curl http://localhost:8080/api/leave-requests \
  -u admin:admin123

# Custom pagination and sorting
curl "http://localhost:8080/api/leave-requests?page=0&size=5&sortBy=startDate&sortDir=asc" \
  -u admin:admin123
```

**Response (200 OK):**
```json
{
  "content": [...],
  "page": 0,
  "size": 5,
  "totalElements": 25,
  "totalPages": 5,
  "last": false
}
```

#### 3. Get Leave Request by ID

```bash
curl http://localhost:8080/api/leave-requests/1 \
  -u admin:admin123
```

#### 4. Update Leave Request

```bash
curl -X PUT http://localhost:8080/api/leave-requests/1 \
  -u user:user123 \
  -H "Content-Type: application/json" \
  -d '{
    "reason": "Updated vacation plans",
    "startDate": "2026-06-05",
    "endDate": "2026-06-15"
  }'
```

#### 5. Delete Leave Request

```bash
curl -X DELETE http://localhost:8080/api/leave-requests/1 \
  -u admin:admin123
```

**Response:** `204 No Content`

#### 6. Get Leave Requests by Employee ID

```bash
curl http://localhost:8080/api/leave-requests/employees/1 \
  -u admin:admin123
```

---

### Leave Request Approval/Rejection Endpoints

**Base Path:** `/api/leave-management/employees`

**Required Role:** `ADMIN`

#### 1. Approve Leave Request

```bash
curl -X PUT http://localhost:8080/api/leave-management/employees/leave-requests/1/approve \
  -u admin:admin123
```

**Response:** `200 OK`

The leave request status changes from `PENDING` to `APPROVED`.

#### 2. Reject Leave Request

```bash
curl -X PUT http://localhost:8080/api/leave-management/employees/leave-requests/1/reject \
  -u admin:admin123
```

**Response:** `200 OK`

The leave request status changes from `PENDING` to `REJECTED`.

---

### Filtered Leave Request Queries

#### Get Leave Requests by Status

```bash
curl http://localhost:8080/api/leave-management/employees/1/leave-requests/PENDING \
  -u admin:admin123
```

Valid statuses: `PENDING`, `APPROVED`, `REJECTED`

#### Get Leave Requests by Date Range

```bash
curl http://localhost:8080/api/leave-management/employees/1/leave-requests/2026-06-01/2026-06-30 \
  -u admin:admin123
```

Returns leave requests where the leave period falls within the specified date range.

---

## 🔐 Authentication

### Basic Authentication

All API endpoints require authentication using HTTP Basic Auth.

**Example with curl:**
```bash
curl -u username:password http://localhost:8080/api/...
```

**Example with headers:**
```bash
curl http://localhost:8080/api/... \
  -H "Authorization: Basic $(echo -n 'username:password' | base64)"
```

### Role-Based Access Control

| Endpoint Pattern                      | Required Role     | Description                  |
|---------------------------------------|-------------------|------------------------------|
| `/api/leave-management/employees/**`  | `ROLE_ADMIN`      | Employee management          |
| `/api/leave-requests/**`              | `ROLE_ADMIN` or `ROLE_USER` | Leave request operations |

### CSRF Protection

CSRF protection is disabled for this REST API as it uses stateless Basic Authentication. For production environments with session-based authentication, CSRF should be enabled.

---

## 🧪 Testing

### Manual Testing with cURL

All examples above can be used for manual testing. Here are some common test scenarios:

#### Test Validation

```bash
# Test invalid email format
curl -X POST http://localhost:8080/api/leave-management/employees \
  -u admin:admin123 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test User",
    "email": "invalid-email",
    "department": "IT"
  }'
```

Expected: `400 Bad Request` with validation error message

#### Test Business Logic Validation

```bash
# Test end date before start date
curl -X POST http://localhost:8080/api/leave-requests/employees/1 \
  -u user:user123 \
  -H "Content-Type: application/json" \
  -d '{
    "reason": "Invalid leave request",
    "startDate": "2026-06-10",
    "endDate": "2026-06-01"
  }'
```

Expected: `400 Bad Request` with message "End date must be after start date"

#### Test Overlapping Leaves

Create a leave request, then try to create another that overlaps:

```bash
# First request: June 1-10
curl -X POST http://localhost:8080/api/leave-requests/employees/1 \
  -u user:user123 \
  -H "Content-Type: application/json" \
  -d '{
    "reason": "First leave",
    "startDate": "2026-06-01",
    "endDate": "2026-06-10"
  }'

# Second request: June 5-15 (overlaps)
curl -X POST http://localhost:8080/api/leave-requests/employees/1 \
  -u user:user123 \
  -H "Content-Type: application/json" \
  -d '{
    "reason": "Overlapping leave",
    "startDate": "2026-06-05",
    "endDate": "2026-06-15"
  }'
```

Expected: `400 Bad Request` with overlap detection message

---

## 📁 Project Structure

```
employeeleavemanagement/
├── src/main/java/com/example/employeeleavemanagement/
│   ├── config/
│   │   └── SecurityConfig.java          # Security configuration
│   ├── controller/
│   │   ├── EmployeeController.java      # Employee REST endpoints
│   │   ├── LeaveRequestController.java  # Leave request REST endpoints
│   │   └── InfoController.java          # Application info endpoint
│   ├── dto/
│   │   ├── EmployeeRequest.java         # Employee creation/update DTO
│   │   ├── EmployeeResponse.java        # Employee response DTO
│   │   ├── LeaveRequest.java            # Leave request DTO
│   │   ├── LeaveRequestResponse.java    # Leave request response DTO
│   │   └── PagedResponse.java           # Generic pagination wrapper
│   ├── entity/
│   │   ├── Employee.java                # Employee JPA entity
│   │   ├── LeaveRequest.java            # Leave request JPA entity
│   │   └── LeaveStatus.java             # Leave status enum
│   ├── exception/
│   │   ├── BusinessLogicException.java  # Custom business logic exception
│   │   ├── ErrorResponse.java           # Standardized error response
│   │   ├── GlobalExceptionHandler.java  # Centralized exception handling
│   │   └── ResourceNotFoundException.java # 404 exception
│   ├── mapper/
│   │   └── ResponseMapper.java          # Entity to DTO mapper
│   ├── repository/
│   │   ├── EmployeeRepository.java      # Employee data access
│   │   └── LeaveRequestRepository.java  # Leave request data access
│   ├── service/
│   │   ├── EmployeeService.java         # Employee business logic
│   │   └── LeaveRequestService.java     # Leave request business logic
│   ├── validator/
│   │   └── LeaveRequestValidator.java   # Business rule validation
│   └── EmployeeleavemanagementApplication.java
├── src/main/resources/
│   └── application.properties           # Application configuration
├── pom.xml                              # Maven dependencies
└── README.md                            # This file
```

---

## 🎯 Key Design Decisions

### 1. Enum for Leave Status

Using `LeaveStatus` enum instead of hardcoded strings provides:
- Type safety at compile time
- Auto-completion in IDEs
- Prevents typos and invalid values
- Easier refactoring

### 2. Response DTOs

Separating entities from API responses:
- Prevents exposing internal data structures
- Allows API evolution without database changes
- Better control over serialized data
- Cleaner separation of concerns

### 3. Pagination

Implementing pagination for list endpoints:
- Improves performance with large datasets
- Reduces memory consumption
- Better user experience
- Standard REST API practice

### 4. Audit Fields

Automatic timestamp tracking:
- Provides audit trail for compliance
- Helps with debugging
- No manual timestamp management needed
- Consistent across all entities

### 5. Centralized Exception Handling

Using `@RestControllerAdvice`:
- Consistent error response format
- Proper HTTP status codes
- Clean controller code
- Easy to extend with new exception types

---

## 🚧 Future Enhancements

The following features are planned for future releases:

### Security Enhancements
- [ ] JWT token-based authentication
- [ ] Refresh token mechanism
- [ ] OAuth2 integration
- [ ] Password encryption for stored credentials
- [ ] Rate limiting

### Database
- [ ] MySQL/PostgreSQL support for production
- [ ] Database migration scripts (Flyway/Liquibase)
- [ ] Connection pooling optimization

### API Features
- [ ] Swagger/OpenAPI documentation
- [ ] API versioning
- [ ] GraphQL endpoint option
- [ ] WebSocket for real-time notifications
- [ ] Email notifications for leave approvals

### Monitoring & Observability
- [ ] Spring Boot Actuator endpoints
- [ ] Metrics collection (Prometheus)
- [ ] Distributed tracing
- [ ] Log aggregation (ELK stack)

### Testing
- [ ] Unit tests (JUnit 5, Mockito)
- [ ] Integration tests
- [ ] API contract tests
- [ ] Performance tests
- [ ] Security tests

### Additional Features
- [ ] Leave balance tracking
- [ ] Leave type categorization (vacation, sick, personal)
- [ ] Manager approval workflow
- [ ] Calendar integration
- [ ] Reporting and analytics dashboard
- [ ] Export to PDF/Excel

---

## 📝 License

This project is for educational and demonstration purposes.

---

## 👥 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

---

## 📞 Support

For issues, questions, or contributions, please open an issue in the repository.

---

**Built with ❤️ using Spring Boot**
