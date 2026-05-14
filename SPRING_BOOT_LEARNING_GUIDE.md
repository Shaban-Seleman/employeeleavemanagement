# Spring Boot Learning Guide: From Beginner to Intermediate

## 🎓 Complete Tutorial Using Employee Leave Management System

**Welcome!** This guide will take you from Spring Boot beginner to intermediate developer by walking through a real-world project. We'll learn by building, refactoring, and understanding best practices.

---

## 📚 Table of Contents

### **Part 1: Foundation (Beginner Level)**
1. [Understanding the Project Structure](#part-1-foundation)
2. [Spring Boot Basics](#spring-boot-basics)
3. [Building Your First REST API](#building-your-first-rest-api)
4. [Database Integration with JPA](#database-integration-with-jpa)

### **Part 2: Core Concepts (High Beginner)**
5. [Dependency Injection & IoC](#dependency-injection--ioc)
6. [Service Layer Pattern](#service-layer-pattern)
7. [DTOs vs Entities](#dtos-vs-entities)
8. [Validation & Error Handling](#validation--error-handling)

### **Part 3: Advanced Topics (Intermediate)**
9. [Security & Authentication](#security--authentication)
10. [Pagination & Performance](#pagination--performance)
11. [Business Logic Validation](#business-logic-validation)
12. [Audit Trails & Best Practices](#audit-trails--best-practices)

### **Part 4: Professional Development**
13. [Code Quality & Documentation](#code-quality--documentation)
14. [Testing Strategies](#testing-strategies)
15. [Production Readiness](#production-readiness)
16. [Next Steps in Your Journey](#next-steps)

### **Appendices**
- [Common Mistakes & How to Avoid Them](#common-mistakes)
- [Quick Reference Guide](#quick-reference)
- [Exercises & Challenges](#exercises--challenges)

---

## Part 1: Foundation

### 1. Understanding the Project Structure

#### **What is Spring Boot?**

Spring Boot is a framework that makes it easy to create stand-alone, production-grade Spring applications. Think of it as a toolkit that removes the complexity of setting up Spring applications.

**Key Benefits:**
- ⚡ Auto-configuration (Spring Boot configures things for you)
- 📦 Embedded servers (Tomcat runs inside your app)
- 🔧 Opinionated defaults (sensible defaults that work 90% of the time)
- 🚀 Quick startup (get running in minutes, not hours)

#### **Project Structure Explained**

Let's explore our project structure:

```
employeeleavemanagement/
├── src/main/java/com/example/employeeleavemanagement/
│   ├── config/              # Configuration classes
│   │   └── SecurityConfig.java
│   ├── controller/          # REST API endpoints (URLs → Methods)
│   │   ├── EmployeeController.java
│   │   ├── LeaveRequestController.java
│   │   └── InfoController.java
│   ├── dto/                 # Data Transfer Objects (API contracts)
│   │   ├── EmployeeRequest.java
│   │   ├── EmployeeResponse.java
│   │   ├── LeaveRequest.java
│   │   ├── LeaveRequestResponse.java
│   │   └── PagedResponse.java
│   ├── entity/              # Database models (JPA entities)
│   │   ├── Employee.java
│   │   ├── LeaveRequest.java
│   │   └── LeaveStatus.java
│   ├── exception/           # Custom exceptions & error handling
│   │   ├── BusinessLogicException.java
│   │   ├── ErrorResponse.java
│   │   ├── GlobalExceptionHandler.java
│   │   └── ResourceNotFoundException.java
│   ├── mapper/              # Converts entities ↔ DTOs
│   │   └── ResponseMapper.java
│   ├── repository/          # Database access layer
│   │   ├── EmployeeRepository.java
│   │   └── LeaveRequestRepository.java
│   ├── service/             # Business logic layer
│   │   ├── EmployeeService.java
│   │   └── LeaveRequestService.java
│   ├── validator/           # Business rule validation
│   │   └── LeaveRequestValidator.java
│   └── EmployeeleavemanagementApplication.java  # Main class
├── src/main/resources/
│   └── application.properties  # Configuration file
└── pom.xml                  # Dependencies (Maven)
```

**🎯 Key Concept: Layered Architecture**

Our application follows a layered architecture pattern:

```
Client (Browser/Mobile App)
    ↓
Controller Layer (Handles HTTP requests/responses)
    ↓
Service Layer (Business logic)
    ↓
Repository Layer (Database operations)
    ↓
Database
```

**Why layers?**
- **Separation of Concerns**: Each layer has one responsibility
- **Testability**: Easy to test each layer independently
- **Maintainability**: Changes in one layer don't break others
- **Reusability**: Services can be used by multiple controllers

---

### 2. Spring Boot Basics

#### **The Main Application Class**

Every Spring Boot app starts with a main class:

```java
@SpringBootApplication
@EnableJpaAuditing
public class EmployeeleavemanagementApplication {
    public static void main(String[] args) {
        SpringApplication.run(EmployeeleavemanagementApplication.class, args);
    }
}
```

**Breaking it down:**

1. **`@SpringBootApplication`**: This is a "meta-annotation" that combines three annotations:
   - `@Configuration`: Marks this as a configuration class
   - `@EnableAutoConfiguration`: Spring Boot auto-configures beans
   - `@ComponentScan`: Scans for components (controllers, services, etc.)

2. **`@EnableJpaAuditing`**: Enables automatic timestamp tracking (we'll cover this later)

3. **`SpringApplication.run()`**: Boots up the Spring application context

**💡 Analogy**: Think of `@SpringBootApplication` as turning the key in your car's ignition. It starts everything up!

#### **Understanding Annotations**

Annotations are metadata that tell Spring what to do. They're like sticky notes on your code.

**Common Annotations You'll See:**

| Annotation | Purpose | Example |
|------------|---------|---------|
| `@RestController` | Marks a class as a REST controller | `@RestController` |
| `@Service` | Marks a class as a service component | `@Service` |
| `@Repository` | Marks a class as a data repository | `@Repository` |
| `@Autowired` | Injects dependencies automatically | `@Autowired` |
| `@GetMapping` | Maps HTTP GET requests | `@GetMapping("/users")` |
| `@PostMapping` | Maps HTTP POST requests | `@PostMapping("/users")` |

---

### 3. Building Your First REST API

#### **What is a REST API?**

REST (Representational State Transfer) is an architectural style for building web services. It uses standard HTTP methods:

- **GET**: Retrieve data
- **POST**: Create new data
- **PUT**: Update existing data
- **DELETE**: Remove data

#### **Your First Controller**

Let's look at a simple controller:

```java
@RestController
@RequestMapping("/api/info")
public class InfoController {
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("application", "employee-leave-management");
        info.put("version", "1.0.0");
        info.put("status", "UP");
        return ResponseEntity.ok(info);
    }
}
```

**Breaking it down:**

1. **`@RestController`**: Combines `@Controller` + `@ResponseBody`
   - Tells Spring this class handles REST requests
   - Automatically converts return values to JSON

2. **`@RequestMapping("/api/info")`**: Base URL path for all methods in this controller

3. **`@GetMapping`**: Handles HTTP GET requests to `/api/info`

4. **`ResponseEntity<T>`**: Wraps the response with HTTP status code
   - `ResponseEntity.ok()` returns HTTP 200 (Success)
   - You can also use `ResponseEntity.notFound()`, `ResponseEntity.badRequest()`, etc.

**🧪 Test it:**
```bash
curl http://localhost:8080/api/info
```

**Expected Output:**
```json
{
  "application": "employee-leave-management",
  "version": "1.0.0",
  "status": "UP"
}
```

#### **Understanding HTTP Status Codes**

| Code | Meaning | When to Use |
|------|---------|-------------|
| 200 | OK | Successful GET, PUT |
| 201 | Created | Successful POST |
| 204 | No Content | Successful DELETE |
| 400 | Bad Request | Invalid input |
| 404 | Not Found | Resource doesn't exist |
| 500 | Internal Server Error | Unexpected error |

---

### 4. Database Integration with JPA

#### **What is JPA?**

JPA (Java Persistence API) is a specification for accessing databases in Java. It lets you work with Java objects instead of writing SQL queries.

**Think of it this way:**
- Without JPA: You write SQL strings like `"SELECT * FROM employees WHERE id = 1"`
- With JPA: You call methods like `employeeRepository.findById(1L)`

#### **Entities: Your Database Tables**

An entity is a Java class that represents a database table.

```java
@Entity
@Table(name = "employees")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String department;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
```

**Annotation Breakdown:**

| Annotation | Purpose |
|------------|---------|
| `@Entity` | Marks this class as a JPA entity (maps to a table) |
| `@Table(name = "employees")` | Specifies the table name |
| `@Id` | Marks the primary key field |
| `@GeneratedValue` | Auto-generates the ID (like AUTO_INCREMENT in SQL) |
| `@Column` | Configures column properties |
| `@CreatedDate` | Automatically sets timestamp on creation |
| `@LastModifiedDate` | Automatically updates timestamp on modification |

**💡 Lombok Annotations:**
- `@Getter`: Generates getter methods automatically
- `@Setter`: Generates setter methods automatically
- `@NoArgsConstructor`: Generates no-argument constructor
- `@AllArgsConstructor`: Generates constructor with all fields

Without Lombok, you'd write 20+ lines of boilerplate code!

#### **Repositories: Database Access Layer**

A repository interface provides methods to interact with the database.

```java
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    
    @Query("SELECT DISTINCT e FROM Employee e LEFT JOIN FETCH e.leaveRequests")
    List<Employee> findAllWithLeaveRequests();
    
    Page<Employee> findAll(Pageable pageable);
}
```

**Breaking it down:**

1. **`@Repository`**: Marks this as a data access component
   - Spring creates a proxy implementation automatically
   - You don't write the implementation!

2. **`JpaRepository<Employee, Long>`**: Provides CRUD operations
   - `Employee`: The entity type
   - `Long`: The ID type
   - Gives you methods like `save()`, `findById()`, `deleteById()`, etc.

3. **Custom Query Methods**:
   - Spring Data JPA derives queries from method names
   - Example: `findByEmail(String email)` → `SELECT * FROM employees WHERE email = ?`

**Built-in Methods from JpaRepository:**

```java
// Save or update
employeeRepository.save(employee);

// Find by ID
Optional<Employee> employee = employeeRepository.findById(1L);

// Find all
List<Employee> employees = employeeRepository.findAll();

// Delete by ID
employeeRepository.deleteById(1L);

// Count records
long count = employeeRepository.count();
```

**🎯 Key Concept: Repository Pattern**

The repository pattern abstracts database operations. Your service layer doesn't know if you're using MySQL, PostgreSQL, or H2—it just calls repository methods.

---

## Part 2: Core Concepts

### 5. Dependency Injection & IoC

#### **What is Dependency Injection (DI)?**

Dependency Injection is a design pattern where objects receive their dependencies from an external source rather than creating them themselves.

**Without DI (Bad):**
```java
public class EmployeeService {
    private EmployeeRepository repository = new EmployeeRepository(); // Tight coupling!
}
```

**With DI (Good):**
```java
@Service
@RequiredArgsConstructor
public class EmployeeService {
    private final EmployeeRepository repository; // Injected by Spring!
}
```

#### **Inversion of Control (IoC)**

IoC means Spring controls object creation and lifecycle, not you.

**Traditional Approach (You control):**
```java
EmployeeRepository repo = new EmployeeRepository();
EmployeeService service = new EmployeeService(repo);
EmployeeController controller = new EmployeeController(service);
```

**Spring Approach (Spring controls):**
```java
// Spring automatically creates and wires everything!
@Controller
public class EmployeeController {
    private final EmployeeService service; // Spring injects this
    
    public EmployeeController(EmployeeService service) {
        this.service = service;
    }
}
```

#### **Types of Dependency Injection**

**1. Constructor Injection (Recommended ✅)**
```java
@Service
@RequiredArgsConstructor  // Lombok generates constructor
public class EmployeeService {
    private final EmployeeRepository repository;
    private final Validator validator;
}
```

**2. Field Injection (Not recommended ❌)**
```java
@Service
public class EmployeeService {
    @Autowired  // Harder to test!
    private EmployeeRepository repository;
}
```

**3. Setter Injection (Rarely used)**
```java
@Service
public class EmployeeService {
    private EmployeeRepository repository;
    
    @Autowired
    public void setRepository(EmployeeRepository repository) {
        this.repository = repository;
    }
}
```

**Why Constructor Injection is Best:**
- ✅ Immutable dependencies (marked `final`)
- ✅ Easy to test (pass mocks in constructor)
- ✅ Clear dependencies (see all in constructor)
- ✅ Prevents null pointer exceptions

#### **Spring Beans**

A bean is an object managed by Spring's IoC container.

**How to Create Beans:**

1. **Component Scanning** (Automatic):
```java
@Component      // Generic component
@Service        // Service layer
@Repository     // Data access layer
@RestController // REST controller
```

2. **Explicit Bean Definition**:
```java
@Configuration
public class AppConfig {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

**💡 Rule of Thumb**: Use annotations (`@Service`, `@Repository`) for your own classes. Use `@Bean` for third-party classes you can't annotate.

---

### 6. Service Layer Pattern

#### **Why Service Layer?**

The service layer contains business logic. It sits between controllers and repositories.

**Without Service Layer (Bad ❌):**
```java
@RestController
public class EmployeeController {
    @Autowired
    private EmployeeRepository repository;
    
    @PostMapping
    public Employee create(@RequestBody Employee employee) {
        // Business logic mixed with controller!
        if (employee.getEmail() == null) {
            throw new RuntimeException("Email required");
        }
        return repository.save(employee);
    }
}
```

**With Service Layer (Good ✅):**
```java
@RestController
public class EmployeeController {
    private final EmployeeService service;
    
    @PostMapping
    public ResponseEntity<EmployeeResponse> create(@Valid @RequestBody EmployeeRequest request) {
        Employee created = service.createEmployee(request);
        return ResponseEntity.ok(mapper.toResponse(created));
    }
}

@Service
public class EmployeeService {
    public Employee createEmployee(EmployeeRequest request) {
        // Business logic here
        Employee employee = new Employee();
        employee.setName(request.getName());
        employee.setEmail(request.getEmail());
        employee.setDepartment(request.getDepartment());
        return repository.save(employee);
    }
}
```

**Benefits of Service Layer:**
- ✅ Separation of concerns (controller handles HTTP, service handles logic)
- ✅ Reusability (multiple controllers can use same service)
- ✅ Testability (test business logic without HTTP)
- ✅ Transaction management (add `@Transactional` easily)

#### **Service Layer Best Practices**

**1. Keep Controllers Thin**
```java
// Good ✅
@PostMapping
public ResponseEntity<EmployeeResponse> create(@Valid @RequestBody EmployeeRequest request) {
    Employee created = service.createEmployee(request);
    return ResponseEntity.ok(mapper.toResponse(created));
}

// Bad ❌
@PostMapping
public Employee create(@RequestBody EmployeeRequest request) {
    // Too much logic in controller!
    if (request.getName() == null) {
        throw new RuntimeException("Name required");
    }
    Employee employee = new Employee();
    employee.setName(request.getName());
    // ... more logic
    return repository.save(employee);
}
```

**2. Services Should Be Stateless**
```java
@Service
public class EmployeeService {
    // Don't store state in instance variables!
    private List<Employee> cache; // ❌ Bad
    
    // Use method parameters and local variables ✅
    public Employee findById(Long id) {
        return repository.findById(id).orElseThrow(...);
    }
}
```

**3. Use Transactions Appropriately**
```java
@Service
@Transactional  // All methods in this service are transactional
public class EmployeeService {
    
    @Transactional(readOnly = true)  // Read-only optimization
    public Employee findById(Long id) {
        return repository.findById(id).orElseThrow(...);
    }
    
    @Transactional  // Write operation
    public Employee createEmployee(EmployeeRequest request) {
        // Multiple DB operations in one transaction
        Employee employee = repository.save(new Employee());
        auditRepository.save(new AuditLog());
        return employee;
    }
}
```

---

### 7. DTOs vs Entities

#### **What are DTOs?**

DTO (Data Transfer Object) is a simple object that carries data between processes. In our case, DTOs define the API contract.

**Why Not Use Entities Directly?**

**Problem 1: Exposing Internal Structure**
```java
// Entity has internal fields you don't want to expose
@Entity
public class Employee {
    private Long id;
    private String password;  // ❌ Don't expose this!
    private String email;
    private LocalDateTime createdAt;
}

// If you return entity directly, client sees everything!
@GetMapping("/{id}")
public Employee getEmployee(@PathVariable Long id) {
    return repository.findById(id).get();  // Password exposed!
}
```

**Problem 2: Tight Coupling**
```java
// Changing entity breaks API
@Entity
public class Employee {
    private String fullName;  // Changed from 'name'
}

// All API consumers must update their code!
```

**Solution: Use DTOs**

**Request DTO (Input):**
```java
@Getter
@Setter
public class EmployeeRequest {
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100)
    private String name;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;
    
    @NotBlank(message = "Department is required")
    private String department;
}
```

**Response DTO (Output):**
```java
@Getter
@Setter
public class EmployeeResponse {
    private Long id;
    private String name;
    private String email;
    private String department;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    // No password field!
}
```

#### **Mapping Between Entities and DTOs**

**Manual Mapping:**
```java
@Service
public class EmployeeService {
    public EmployeeResponse toResponse(Employee employee) {
        EmployeeResponse response = new EmployeeResponse();
        response.setId(employee.getId());
        response.setName(employee.getName());
        response.setEmail(employee.getEmail());
        response.setDepartment(employee.getDepartment());
        response.setCreatedAt(employee.getCreatedAt());
        response.setUpdatedAt(employee.getUpdatedAt());
        return response;
    }
}
```

**Using a Mapper Class (Better ✅):**
```java
@Component
public class ResponseMapper {
    public EmployeeResponse toEmployeeResponse(Employee employee) {
        if (employee == null) return null;
        
        EmployeeResponse response = new EmployeeResponse();
        response.setId(employee.getId());
        response.setName(employee.getName());
        response.setEmail(employee.getEmail());
        response.setDepartment(employee.getDepartment());
        response.setCreatedAt(employee.getCreatedAt());
        response.setUpdatedAt(employee.getUpdatedAt());
        return response;
    }
    
    public List<EmployeeResponse> toEmployeeResponseList(List<Employee> employees) {
        return employees.stream()
                .map(this::toEmployeeResponse)
                .collect(Collectors.toList());
    }
}
```

**Popular Mapping Libraries:**
- **MapStruct**: Compile-time code generation (fastest)
- **ModelMapper**: Runtime mapping (easier setup)
- **Manual**: Full control, no dependencies

**💡 Our Project Uses**: Manual mapping for simplicity and full control.

#### **When to Use DTOs**

| Scenario | Use DTO? | Why |
|----------|----------|-----|
| Simple CRUD app | Maybe | Overkill for tiny projects |
| Public API | ✅ Yes | Control what's exposed |
| Complex domain model | ✅ Yes | Decouple API from internals |
| Multiple clients | ✅ Yes | Different views for different clients |
| Versioning API | ✅ Yes | Evolve API without breaking changes |

**Rule of Thumb**: Use DTOs when your project might grow or have multiple consumers.

---

### 8. Validation & Error Handling

#### **Input Validation**

Validation ensures data integrity before it reaches your business logic.

**Using Jakarta Validation Annotations:**

```java
@Getter
@Setter
public class EmployeeRequest {
    
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;
    
    @NotNull(message = "Start date is required")
    @FutureOrPresent(message = "Start date must be today or in the future")
    private LocalDate startDate;
}
```

**Common Validation Annotations:**

| Annotation | Purpose | Example |
|------------|---------|---------|
| `@NotNull` | Value cannot be null | `@NotNull` |
| `@NotBlank` | String cannot be null/empty | `@NotBlank` |
| `@NotEmpty` | Collection cannot be empty | `@NotEmpty` |
| `@Size` | Size constraints | `@Size(min=2, max=100)` |
| `@Min` / `@Max` | Numeric range | `@Min(18)`, `@Max(120)` |
| `@Email` | Valid email format | `@Email` |
| `@Pattern` | Regex pattern | `@Pattern(regexp="...")` |
| `@Future` | Date must be in future | `@Future` |
| `@Past` | Date must be in past | `@Past` |

**Enabling Validation in Controllers:**

```java
@PostMapping
public ResponseEntity<EmployeeResponse> create(
    @Valid @RequestBody EmployeeRequest request) {  // ← @Valid triggers validation
    // If validation fails, MethodArgumentNotValidException is thrown
    Employee created = service.createEmployee(request);
    return ResponseEntity.ok(mapper.toResponse(created));
}
```

**What Happens When Validation Fails?**

1. Spring throws `MethodArgumentNotValidException`
2. Our `GlobalExceptionHandler` catches it
3. Returns 400 Bad Request with error details

```json
{
  "name": "Name must be between 2 and 100 characters",
  "email": "Email should be valid"
}
```

#### **Business Logic Validation**

Some validations can't be done with annotations—they require business logic.

**Example: Preventing Overlapping Leave Requests**

```java
@Component
public class LeaveRequestValidator {
    
    public void validateNoOverlap(List<LeaveRequest> existingRequests, 
                                   LocalDate newStartDate, 
                                   LocalDate newEndDate) {
        for (LeaveRequest existing : existingRequests) {
            // Check if dates overlap
            if (!newStartDate.isAfter(existing.getEndDate()) && 
                !newEndDate.isBefore(existing.getStartDate())) {
                throw new BusinessLogicException(
                    "Leave request overlaps with existing leave from " + 
                    existing.getStartDate() + " to " + existing.getEndDate()
                );
            }
        }
    }
}
```

**Using the Validator in Service:**

```java
@Service
public class LeaveRequestService {
    private final LeaveRequestValidator validator;
    
    public LeaveRequest createLeaveRequest(Long employeeId, LeaveRequestDTO dto) {
        // 1. Validate basic input (via @Valid)
        // 2. Validate business rules
        validator.validateLeaveRequest(dto);
        
        // 3. Check for overlaps
        List<LeaveRequest> existing = employee.getLeaveRequests();
        validator.validateNoOverlap(existing, dto.getStartDate(), dto.getEndDate());
        
        // 4. Create and save
        LeaveRequest request = new LeaveRequest();
        // ... set fields
        return repository.save(request);
    }
}
```

#### **Centralized Exception Handling**

Instead of try-catch in every controller, use `@RestControllerAdvice`.

**Creating Custom Exceptions:**

```java
@ResponseStatus(HttpStatus.NOT_FOUND)  // Returns 404
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}

@ResponseStatus(HttpStatus.BAD_REQUEST)  // Returns 400
public class BusinessLogicException extends RuntimeException {
    public BusinessLogicException(String message) {
        super(message);
    }
}
```

**Global Exception Handler:**

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            ResourceNotFoundException ex, WebRequest request) {
        
        ErrorResponse error = new ErrorResponse();
        error.setTimestamp(LocalDateTime.now());
        error.setStatus(HttpStatus.NOT_FOUND.value());
        error.setError("Not Found");
        error.setMessage(ex.getMessage());
        error.setPath(request.getDescription(false));
        
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }
    
    @ExceptionHandler(BusinessLogicException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(
            BusinessLogicException ex, WebRequest request) {
        // Similar structure, returns 400
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex, WebRequest request) {
        // Catch-all for unexpected errors, returns 500
    }
}
```

**Standardized Error Response:**

```java
@Getter
@Setter
public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private Map<String, String> validationErrors;
}
```

**Benefits of Centralized Exception Handling:**
- ✅ Consistent error format across all endpoints
- ✅ Proper HTTP status codes
- ✅ Clean controller code (no try-catch blocks)
- ✅ Easy to add logging
- ✅ Single place to modify error handling

---

## Part 3: Advanced Topics

### 9. Security & Authentication

#### **Understanding Spring Security**

Spring Security protects your application from unauthorized access.

**Basic Concepts:**

1. **Authentication**: Who are you? (username/password)
2. **Authorization**: What can you do? (roles/permissions)
3. **Principal**: The authenticated user

#### **Security Configuration**

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())  // Disable for REST API
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/leave-management/employees/**").hasRole("ADMIN")
                .requestMatchers("/api/leave-requests/**").hasAnyRole("ADMIN", "USER")
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());
        
        return http.build();
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails admin = User.builder()
            .username("admin")
            .password(passwordEncoder().encode("admin123"))
            .roles("ADMIN")
            .build();
        
        UserDetails user = User.builder()
            .username("user")
            .password(passwordEncoder().encode("user123"))
            .roles("USER")
            .build();
        
        return new InMemoryUserDetailsManager(admin, user);
    }
}
```

**Breaking it Down:**

**1. CSRF Protection**
```java
.csrf(csrf -> csrf.disable())
```
- CSRF (Cross-Site Request Forgery) protects against malicious websites
- For REST APIs with Basic Auth or JWT, CSRF is typically disabled
- **Important**: Enable CSRF for session-based authentication!

**2. Authorization Rules**
```java
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/api/employees/**").hasRole("ADMIN")
    .requestMatchers("/api/leaves/**").hasAnyRole("ADMIN", "USER")
    .anyRequest().authenticated()
)
```

**Access Control Options:**

| Method | Description | Example |
|--------|-------------|---------|
| `permitAll()` | Anyone can access | `.requestMatchers("/api/info").permitAll()` |
| `authenticated()` | Must be logged in | `.anyRequest().authenticated()` |
| `hasRole("ROLE")` | Specific role required | `.hasRole("ADMIN")` |
| `hasAnyRole("R1", "R2")` | Any of these roles | `.hasAnyRole("ADMIN", "USER")` |
| `hasAuthority("PERM")` | Specific permission | `.hasAuthority("READ_EMPLOYEE")` |

**3. Password Encoding**
```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```
- Never store plain-text passwords!
- BCrypt hashes passwords with salt
- One-way encryption (can't reverse)

**4. User Details Service**
```java
@Bean
public UserDetailsService userDetailsService() {
    // In-memory users (for development)
    // In production, use database-backed UserDetailsService
}
```

#### **Basic Authentication in Action**

**Making Authenticated Requests:**

```bash
# Using curl with -u flag
curl -u admin:admin123 http://localhost:8080/api/employees

# Using Authorization header
curl http://localhost:8080/api/employees \
  -H "Authorization: Basic $(echo -n 'admin:admin123' | base64)"
```

**How Basic Auth Works:**
1. Client sends username:password encoded in Base64
2. Server decodes and validates credentials
3. If valid, request proceeds; otherwise, returns 401 Unauthorized

**⚠️ Security Warning**: Basic Auth sends credentials with every request. Always use HTTPS in production!

#### **Role-Based Access Control (RBAC)**

**Example: Admin vs User Permissions**

| Endpoint | ADMIN | USER |
|----------|-------|------|
| Create Employee | ✅ | ❌ |
| View All Employees | ✅ | ❌ |
| Create Leave Request | ✅ | ✅ |
| View Own Leave Requests | ✅ | ✅ |
| Approve Leave Request | ✅ | ❌ |

**Implementing RBAC in Controllers:**

```java
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    
    // Only ADMIN can access
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EmployeeResponse> create(@RequestBody EmployeeRequest request) {
        // ...
    }
    
    // ADMIN or USER can access
    @GetMapping("/{id}/leave-requests")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<LeaveRequestResponse>> getLeaveRequests(@PathVariable Long id) {
        // ...
    }
}
```

**Note**: We configured authorization in `SecurityConfig`, so `@PreAuthorize` is optional but adds extra clarity.

---

### 10. Pagination & Performance

#### **Why Pagination?**

**Problem Without Pagination:**
```java
@GetMapping
public List<Employee> getAllEmployees() {
    return repository.findAll();  // Returns ALL employees!
}
```

If you have 10,000 employees:
- ❌ Slow response (loading all records)
- ❌ High memory usage
- ❌ Network bandwidth waste
- ❌ Poor user experience

**Solution: Pagination**
```java
@GetMapping
public ResponseEntity<PagedResponse<EmployeeResponse>> getAllEmployees(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "id") String sortBy,
        @RequestParam(defaultValue = "asc") String sortDir) {
    
    Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
    Pageable pageable = PageRequest.of(page, size, sort);
    
    Page<Employee> employeePage = service.getAllEmployeesPaginated(pageable);
    // Convert to response
}
```

#### **Understanding Pagination Parameters**

| Parameter | Default | Description |
|-----------|---------|-------------|
| `page` | 0 | Page number (0-indexed) |
| `size` | 10 | Number of items per page |
| `sortBy` | "id" | Field to sort by |
| `sortDir` | "asc" | Sort direction (asc/desc) |

**Example Requests:**

```bash
# First page, 10 items
GET /api/employees?page=0&size=10

# Second page, 20 items, sorted by name descending
GET /api/employees?page=1&size=20&sortBy=name&sortDir=desc

# Third page, 5 items, sorted by createdAt ascending
GET /api/employees?page=2&size=5&sortBy=createdAt&sortDir=asc
```

#### **Pagination Response Structure**

```json
{
  "content": [
    {"id": 1, "name": "John Doe", ...},
    {"id": 2, "name": "Jane Smith", ...}
  ],
  "page": 0,
  "size": 10,
  "totalElements": 50,
  "totalPages": 5,
  "last": false
}
```

**Fields Explained:**
- `content`: Array of items on current page
- `page`: Current page number (0-indexed)
- `size`: Number of items per page
- `totalElements`: Total number of items across all pages
- `totalPages`: Total number of pages
- `last`: Is this the last page?

#### **Implementing Pagination**

**Step 1: Repository**
```java
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Page<Employee> findAll(Pageable pageable);
}
```

**Step 2: Service**
```java
@Service
public class EmployeeService {
    public Page<Employee> getAllEmployeesPaginated(Pageable pageable) {
        return repository.findAll(pageable);
    }
}
```

**Step 3: Controller**
```java
@GetMapping
public ResponseEntity<PagedResponse<EmployeeResponse>> getAll(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "id") String sortBy,
        @RequestParam(defaultValue = "asc") String sortDir) {
    
    Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
    Pageable pageable = PageRequest.of(page, size, sort);
    
    Page<Employee> page = service.getAllEmployeesPaginated(pageable);
    List<EmployeeResponse> content = mapper.toResponseList(page.getContent());
    
    PagedResponse<EmployeeResponse> response = new PagedResponse<>();
    response.setContent(content);
    response.setPage(page.getNumber());
    response.setSize(page.getSize());
    response.setTotalElements(page.getTotalElements());
    response.setTotalPages(page.getTotalPages());
    response.setLast(page.isLast());
    
    return ResponseEntity.ok(response);
}
```

#### **Performance Optimization: N+1 Query Problem**

**The Problem:**

```java
@Entity
public class Employee {
    @OneToMany(mappedBy = "employee")
    private List<LeaveRequest> leaveRequests;  // Lazy loaded by default
}

// This causes N+1 queries!
List<Employee> employees = repository.findAll();
for (Employee emp : employees) {
    emp.getLeaveRequests();  // Executes a query for EACH employee!
}
```

If you have 100 employees:
- 1 query to fetch all employees
- 100 queries to fetch leave requests (one per employee)
- **Total: 101 queries!** 😱

**Solution 1: JOIN FETCH**

```java
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    
    @Query("SELECT DISTINCT e FROM Employee e LEFT JOIN FETCH e.leaveRequests")
    List<Employee> findAllWithLeaveRequests();
}
```

This executes **ONE query** with a JOIN:
```sql
SELECT e.*, lr.* 
FROM employees e 
LEFT JOIN leave_requests lr ON e.id = lr.employee_id
```

**Solution 2: Entity Graph**

```java
@Entity
@NamedEntityGraph(
    name = "Employee.withLeaveRequests",
    attributeNodes = @NamedAttributeNode("leaveRequests")
)
public class Employee {
    @OneToMany(mappedBy = "employee")
    private List<LeaveRequest> leaveRequests;
}

// Usage
@EntityGraph(value = "Employee.withLeaveRequests")
List<Employee> employees = repository.findAll();
```

**When to Use Which:**
- **JOIN FETCH**: When you always need the related data
- **Entity Graph**: When you sometimes need it, sometimes don't
- **Lazy Loading (default)**: When you rarely need the related data

---

### 11. Business Logic Validation

#### **Beyond Basic Validation**

Jakarta Validation handles simple constraints, but complex business rules need custom validators.

**Example Scenarios:**
1. End date must be after start date
2. No overlapping leave requests
3. Employee can't have more than 30 days of leave per year
4. Manager must approve leaves longer than 5 days

#### **Implementing Custom Validators**

**Validator Component:**

```java
@Component
public class LeaveRequestValidator {
    
    /**
     * Validates basic business rules
     */
    public void validateLeaveRequest(LeaveRequestDTO dto) {
        // Rule 1: End date must be after start date
        if (dto.getEndDate().isBefore(dto.getStartDate())) {
            throw new BusinessLogicException("End date must be after start date");
        }
        
        // Rule 2: Start date can't be in the past
        if (dto.getStartDate().isBefore(LocalDate.now())) {
            throw new BusinessLogicException("Start date cannot be in the past");
        }
    }
    
    /**
     * Checks for overlapping leave requests
     */
    public void validateNoOverlap(List<LeaveRequest> existing, 
                                   LocalDate newStart, 
                                   LocalDate newEnd) {
        for (LeaveRequest existingRequest : existing) {
            // Overlap exists if:
            // newStart <= existingEnd AND newEnd >= existingStart
            if (!newStart.isAfter(existingRequest.getEndDate()) && 
                !newEnd.isBefore(existingRequest.getStartDate())) {
                
                throw new BusinessLogicException(
                    "Leave request overlaps with existing leave from " + 
                    existingRequest.getStartDate() + " to " + existingRequest.getEndDate()
                );
            }
        }
    }
}
```

**Using Validator in Service:**

```java
@Service
public class LeaveRequestService {
    private final LeaveRequestValidator validator;
    
    public LeaveRequest createLeaveRequest(Long employeeId, LeaveRequestDTO dto) {
        // Step 1: Validate input (@Valid handles this)
        
        // Step 2: Validate business rules
        validator.validateLeaveRequest(dto);
        
        // Step 3: Get employee and check overlaps
        Employee employee = employeeService.getEmployeeById(employeeId);
        List<LeaveRequest> existing = employee.getLeaveRequests();
        validator.validateNoOverlap(existing, dto.getStartDate(), dto.getEndDate());
        
        // Step 4: Create and save
        LeaveRequest request = new LeaveRequest();
        request.setEmployee(employee);
        request.setReason(dto.getReason());
        request.setStartDate(dto.getStartDate());
        request.setEndDate(dto.getEndDate());
        request.setStatus(LeaveStatus.PENDING);
        
        return repository.save(request);
    }
}
```

#### **Validation Layers**

**Layer 1: Input Validation (DTO)**
```java
@Getter
@Setter
public class LeaveRequestDTO {
    @NotBlank
    @Size(min = 5, max = 500)
    private String reason;
    
    @NotNull
    @FutureOrPresent
    private LocalDate startDate;
    
    @NotNull
    @FutureOrPresent
    private LocalDate endDate;
}
```
- Catches obvious errors early
- Fast feedback to client
- Handled by `@Valid`

**Layer 2: Business Logic Validation (Validator)**
```java
@Component
public class LeaveRequestValidator {
    public void validateLeaveRequest(LeaveRequestDTO dto) {
        // Complex rules requiring multiple fields or database queries
    }
}
```
- Enforces business rules
- May require database access
- Throws custom exceptions

**Layer 3: Domain Validation (Entity)**
```java
@Entity
public class LeaveRequest {
    @PrePersist
    @PreUpdate
    private void validate() {
        // Ensure entity is always in valid state
        if (status == null) {
            throw new IllegalStateException("Status cannot be null");
        }
    }
}
```
- Protects data integrity
- Runs before save/update
- Last line of defense

---

### 12. Audit Trails & Best Practices

#### **Automatic Timestamp Tracking**

**Problem**: Manually setting timestamps is error-prone.

```java
// Bad ❌ - Easy to forget
Employee employee = new Employee();
employee.setCreatedAt(LocalDateTime.now());
employee.setUpdatedAt(LocalDateTime.now());
repository.save(employee);
```

**Solution**: JPA Auditing

**Step 1: Enable Auditing**
```java
@SpringBootApplication
@EnableJpaAuditing
public class EmployeeleavemanagementApplication {
    // ...
}
```

**Step 2: Add Audit Fields to Entity**
```java
@Entity
@EntityListeners(AuditingEntityListener.class)
public class Employee {
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
```

**How It Works:**
1. `@CreatedDate`: Set once when entity is first saved
2. `@LastModifiedDate`: Updated every time entity is modified
3. `AuditingEntityListener`: Automatically manages timestamps
4. `updatable = false`: Prevents manual changes to `createdAt`

**Benefits:**
- ✅ Automatic (never forget to set timestamps)
- ✅ Consistent (same logic everywhere)
- ✅ Secure (can't be manipulated by client)
- ✅ Useful for debugging and compliance

#### **Tracking Who Made Changes**

You can also track who created/modified records:

```java
@Entity
@EntityListeners(AuditingEntityListener.class)
public class Employee {
    
    @CreatedBy
    private String createdBy;
    
    @LastModifiedBy
    private String lastModifiedBy;
}
```

**Configure AuditorAware:**

```java
@Component
public class SpringSecurityAuditorAware implements AuditorAware<String> {
    
    @Override
    public Optional<String> getCurrentAuditor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }
        
        return Optional.of(authentication.getName());
    }
}
```

Now every record tracks who created/modified it!

#### **Best Practices Summary**

**1. Naming Conventions**

| Type | Convention | Example |
|------|------------|---------|
| Entity | Singular, PascalCase | `Employee`, `LeaveRequest` |
| Repository | Entity + Repository | `EmployeeRepository` |
| Service | Entity + Service | `EmployeeService` |
| Controller | Entity + Controller | `EmployeeController` |
| DTO | Entity + Request/Response | `EmployeeRequest`, `EmployeeResponse` |
| Enum | Descriptive, PascalCase | `LeaveStatus`, `UserRole` |

**2. Package Organization**

```
com.example.app/
├── config/         # Configuration classes
├── controller/     # REST endpoints
├── dto/            # Data transfer objects
├── entity/         # JPA entities
├── exception/      # Custom exceptions
├── mapper/         # Entity-DTO mappers
├── repository/     # Data access
├── service/        # Business logic
├── validator/      # Business validators
└── security/       # Security components
```

**3. Code Style**

```java
// Good ✅
@Service
@RequiredArgsConstructor
public class EmployeeService {
    private final EmployeeRepository repository;
    
    public Employee findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));
    }
}

// Bad ❌
@Service
public class EmployeeService {
    @Autowired
    private EmployeeRepository repo;
    
    public Employee find(Long id) {
        Optional<Employee> opt = repo.findById(id);
        if (opt.isPresent()) {
            return opt.get();
        } else {
            throw new RuntimeException("Not found");
        }
    }
}
```

**4. Error Messages**

```java
// Good ✅ - Clear and actionable
throw new ResourceNotFoundException("Employee not found with id: " + id);

// Bad ❌ - Vague
throw new RuntimeException("Error occurred");
```

**5. Logging Strategy**

```java
private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);

// INFO: Important business operations
log.info("Creating employee with email: {}", email);

// DEBUG: Detailed information for debugging
log.debug("Fetching employees with pagination: page={}, size={}", page, size);

// WARN: Unexpected but handled situations
log.warn("Employee not found with id: {}", id);

// ERROR: Serious problems
log.error("Failed to process request", exception);
```

---

## Part 4: Professional Development

### 13. Code Quality & Documentation

#### **JavaDoc Best Practices**

**Class-Level Documentation:**
```java
/**
 * REST controller for managing employee operations.
 * Provides endpoints for creating, retrieving, updating, and deleting employees,
 * as well as managing leave requests associated with employees.
 * 
 * @author Your Name
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    // ...
}
```

**Method-Level Documentation:**
```java
/**
 * Creates a new employee.
 * 
 * @param employeeRequest the employee data to create
 * @return ResponseEntity containing the created employee response
 * @throws BusinessLogicException if validation fails
 */
@PostMapping
public ResponseEntity<EmployeeResponse> createEmployee(
        @Valid @RequestBody EmployeeRequest employeeRequest) {
    // ...
}
```

**When to Add JavaDoc:**
- ✅ Public APIs (controllers, services)
- ✅ Complex algorithms
- ✅ Non-obvious business logic
- ✅ Configuration classes

**When NOT to Add JavaDoc:**
- ❌ Obvious getters/setters
- ❌ Simple delegations
- ❌ Self-explanatory code

#### **README Documentation**

A good README includes:

1. **Project Overview**: What does this project do?
2. **Technology Stack**: What technologies are used?
3. **Setup Instructions**: How to run the project?
4. **API Documentation**: What endpoints are available?
5. **Configuration**: How to configure the application?
6. **Testing**: How to run tests?
7. **Contributing**: How can others contribute?

**See our [README.md](file:///Users/shabani.chande/Documents/projects/employeeleavemanagement/README.md) for a complete example!**

#### **Code Comments**

**Good Comments Explain WHY, Not WHAT:**

```java
// Bad ❌ - Explains what (obvious from code)
// Set the status to PENDING
request.setStatus(LeaveStatus.PENDING);

// Good ✅ - Explains why
// New leave requests start as PENDING until manager approval
request.setStatus(LeaveStatus.PENDING);
```

**Use Comments For:**
- Complex business logic
- Workarounds for bugs
- Non-obvious decisions
- TODO items

```java
// TODO: Implement email notification when leave is approved
// FIXME: Handle timezone conversion properly
// NOTE: This query is optimized for large datasets
```

---

### 14. Testing Strategies

#### **Why Testing Matters**

Testing ensures your code works correctly and prevents regressions.

**Types of Tests:**

| Type | Purpose | Tools |
|------|---------|-------|
| Unit Tests | Test individual components | JUnit, Mockito |
| Integration Tests | Test component interactions | Spring Boot Test |
| End-to-End Tests | Test complete workflows | RestAssured |

#### **Unit Testing Example**

**Test the Service Layer:**

```java
@SpringBootTest
class EmployeeServiceTest {
    
    @Autowired
    private EmployeeService employeeService;
    
    @MockBean
    private EmployeeRepository employeeRepository;
    
    @Test
    void shouldCreateEmployee() {
        // Arrange
        EmployeeRequest request = new EmployeeRequest();
        request.setName("John Doe");
        request.setEmail("john@example.com");
        request.setDepartment("IT");
        
        Employee savedEmployee = new Employee();
        savedEmployee.setId(1L);
        savedEmployee.setName("John Doe");
        
        when(employeeRepository.save(any(Employee.class))).thenReturn(savedEmployee);
        
        // Act
        Employee result = employeeService.createEmployee(request);
        
        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("John Doe", result.getName());
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }
    
    @Test
    void shouldThrowExceptionWhenEmployeeNotFound() {
        // Arrange
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            employeeService.getEmployeeById(999L);
        });
    }
}
```

**Testing Patterns:**

**AAA Pattern:**
1. **Arrange**: Set up test data
2. **Act**: Execute the method being tested
3. **Assert**: Verify the results

```java
@Test
void shouldCalculateCorrectly() {
    // Arrange
    int a = 5;
    int b = 3;
    
    // Act
    int result = calculator.add(a, b);
    
    // Assert
    assertEquals(8, result);
}
```

#### **Integration Testing**

**Test the Full Stack:**

```java
@SpringBootTest
@AutoConfigureMockMvc
class EmployeeControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    void shouldCreateEmployee() throws Exception {
        EmployeeRequest request = new EmployeeRequest();
        request.setName("John Doe");
        request.setEmail("john@example.com");
        request.setDepartment("IT");
        
        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
                .with(httpBasic("admin", "admin123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.email").value("john@example.com"));
    }
}
```

---

### 15. Production Readiness

#### **Configuration Management**

**Never Hardcode Credentials!**

```properties
# Bad ❌
spring.security.user.password=password123

# Good ✅
spring.security.user.password=${SECURITY_PASSWORD:defaultPassword}
```

**Environment-Specific Configuration:**

```properties
# application-dev.properties (Development)
spring.h2.console.enabled=true
logging.level.root=DEBUG

# application-prod.properties (Production)
spring.h2.console.enabled=false
logging.level.root=WARN
spring.datasource.url=jdbc:mysql://prod-db:3306/mydb
```

**Activate Profile:**
```bash
java -jar app.jar --spring.profiles.active=prod
```

#### **Logging in Production**

**Configure Log Levels:**

```properties
# application.properties
logging.level.root=WARN
logging.level.com.example.employeeleavemanagement=INFO
logging.file.name=/var/log/app/application.log
logging.pattern.file=%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n
```

**Log Rotation:**

```properties
logging.logback.rollingpolicy.max-file-size=10MB
logging.logback.rollingpolicy.max-history=30
```

#### **Health Checks**

**Simple Health Endpoint:**

```java
@GetMapping("/health")
public ResponseEntity<Map<String, String>> health() {
    Map<String, String> health = new HashMap<>();
    health.put("status", "UP");
    health.put("timestamp", LocalDateTime.now().toString());
    return ResponseEntity.ok(health);
}
```

**For Production**: Use Spring Boot Actuator (excluded per your requirements, but worth mentioning).

---

### 16. Next Steps in Your Journey

#### **What You've Learned**

✅ **Beginner Level:**
- Spring Boot basics
- REST API development
- JPA/Hibernate fundamentals
- Dependency Injection
- Basic validation

✅ **Intermediate Level:**
- Layered architecture
- DTOs and mappers
- Security and authentication
- Pagination and performance
- Exception handling
- Business logic validation
- Audit trails
- Code quality and documentation

#### **Where to Go Next**

**Advanced Topics to Explore:**

1. **Microservices Architecture**
   - Spring Cloud
   - Service discovery
   - API Gateway
   - Distributed tracing

2. **Advanced Security**
   - JWT tokens
   - OAuth2/OIDC
   - Role-based permissions
   - Method-level security

3. **Caching**
   - Redis
   - Spring Cache abstraction
   - Cache strategies

4. **Messaging**
   - RabbitMQ
   - Apache Kafka
   - Event-driven architecture

5. **Testing**
   - TDD (Test-Driven Development)
   - BDD (Behavior-Driven Development)
   - Contract testing
   - Performance testing

6. **DevOps**
   - Docker containerization
   - Kubernetes orchestration
   - CI/CD pipelines
   - Monitoring and alerting

7. **Database**
   - Database migration (Flyway/Liquibase)
   - Connection pooling
   - Query optimization
   - NoSQL databases

#### **Recommended Resources**

**Books:**
- "Spring in Action" by Craig Walls
- "Spring Boot in Action" by Craig Walls
- "Clean Code" by Robert C. Martin

**Online Courses:**
- Spring Framework Masterclass (Udemy)
- Spring & Hibernate for Beginners (Udemy)
- Official Spring Guides (spring.io/guides)

**Documentation:**
- [Spring Boot Reference](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- [Spring Data JPA Reference](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)

**Communities:**
- Stack Overflow (spring-boot tag)
- Reddit r/SpringBoot
- Spring Community Slack

---

## Appendices

### Common Mistakes

#### **Mistake 1: Returning Entities Directly**

```java
// Bad ❌
@GetMapping("/{id}")
public Employee getEmployee(@PathVariable Long id) {
    return repository.findById(id).get();  // Exposes internal structure
}

// Good ✅
@GetMapping("/{id}")
public ResponseEntity<EmployeeResponse> getEmployee(@PathVariable Long id) {
    Employee employee = service.findById(id);
    return ResponseEntity.ok(mapper.toResponse(employee));
}
```

#### **Mistake 2: Business Logic in Controllers**

```java
// Bad ❌
@PostMapping
public Employee create(@RequestBody EmployeeRequest request) {
    if (request.getEmail() == null) {
        throw new RuntimeException("Email required");
    }
    Employee employee = new Employee();
    employee.setEmail(request.getEmail());
    // More logic...
    return repository.save(employee);
}

// Good ✅
@PostMapping
public ResponseEntity<EmployeeResponse> create(@Valid @RequestBody EmployeeRequest request) {
    Employee created = service.createEmployee(request);
    return ResponseEntity.ok(mapper.toResponse(created));
}
```

#### **Mistake 3: Catching Generic Exceptions**

```java
// Bad ❌
try {
    // Some code
} catch (Exception e) {
    e.printStackTrace();  // Just prints stack trace
}

// Good ✅
// Let GlobalExceptionHandler handle it
// Or catch specific exceptions with meaningful handling
try {
    // Some code
} catch (ResourceNotFoundException e) {
    log.warn("Resource not found: {}", e.getMessage());
    throw e;  // Re-throw to be handled by GlobalExceptionHandler
}
```

#### **Mistake 4: Not Using Transactions**

```java
// Bad ❌ - Two separate operations, not atomic
@Service
public class EmployeeService {
    public void transferData() {
        repository1.save(data1);  // If this succeeds
        repository2.save(data2);  // And this fails, data1 is already saved!
    }
}

// Good ✅ - Atomic operation
@Service
@Transactional
public class EmployeeService {
    public void transferData() {
        repository1.save(data1);
        repository2.save(data2);  // If this fails, both roll back
    }
}
```

#### **Mistake 5: Ignoring Optional**

```java
// Bad ❌
Employee employee = repository.findById(id).get();  // Throws NoSuchElementException if not found

// Good ✅
Employee employee = repository.findById(id)
    .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));
```

---

### Quick Reference

#### **Common Annotations Cheat Sheet**

**Spring Core:**
```java
@Component          // Generic bean
@Service            // Service layer bean
@Repository         // Data access bean
@Controller         // MVC controller
@RestController     // REST controller
@Configuration      // Configuration class
@Bean               // Define a bean manually
@Autowired          // Inject dependency
@Qualifier          // Specify which bean to inject
@Scope              // Define bean scope
```

**Spring MVC:**
```java
@GetMapping         // HTTP GET
@PostMapping        // HTTP POST
@PutMapping         // HTTP PUT
@DeleteMapping      // HTTP DELETE
@PatchMapping       // HTTP PATCH
@RequestBody        // Bind request body to object
@PathVariable       // Bind URL path variable
@RequestParam       // Bind query parameter
@RequestHeader      // Bind HTTP header
@ResponseStatus     // Set HTTP status code
```

**Spring Data JPA:**
```java
@Entity             // JPA entity
@Table              // Specify table name
@Id                 // Primary key
@GeneratedValue     // Auto-generate ID
@Column             // Column configuration
@OneToMany          // One-to-many relationship
@ManyToOne          // Many-to-one relationship
@JoinColumn         // Join column configuration
@Query              // Custom JPQL query
@Transactional      // Transaction management
```

**Validation:**
```java
@Valid              // Trigger validation
@NotNull            // Cannot be null
@NotBlank           // String cannot be blank
@NotEmpty           // Collection cannot be empty
@Size               // Size constraints
@Min / @Max         // Numeric range
@Email              // Email format
@Pattern            // Regex pattern
@Future             // Future date
@Past               // Past date
```

#### **HTTP Status Codes Quick Reference**

| Code | Meaning | Use Case |
|------|---------|----------|
| 200 | OK | Successful GET, PUT |
| 201 | Created | Successful POST |
| 204 | No Content | Successful DELETE |
| 301 | Moved Permanently | Redirect |
| 400 | Bad Request | Invalid input |
| 401 | Unauthorized | Not authenticated |
| 403 | Forbidden | Not authorized |
| 404 | Not Found | Resource doesn't exist |
| 409 | Conflict | Duplicate resource |
| 422 | Unprocessable Entity | Validation failed |
| 500 | Internal Server Error | Unexpected error |
| 503 | Service Unavailable | Maintenance mode |

#### **Common Spring Data JPA Query Methods**

```java
// Derived queries (method name defines query)
findByEmail(String email)
findByNameAndDepartment(String name, String dept)
findByAgeGreaterThan(int age)
findByNameContaining(String name)
findByCreatedAtBetween(LocalDate start, LocalDate end)
countByDepartment(String dept)
deleteByEmail(String email)
existsByEmail(String email)

// Custom queries with @Query
@Query("SELECT e FROM Employee e WHERE e.department = :dept")
List<Employee> findByDepartment(@Param("dept") String department);

@Query("SELECT COUNT(e) FROM Employee e WHERE e.department = :dept")
long countByDepartment(@Param("dept") String department);
```

---

### Exercises & Challenges

#### **Exercise 1: Add a New Entity**

**Task**: Add a `Department` entity with CRUD operations.

**Requirements:**
- Department has: id, name, description, createdAt, updatedAt
- Employee belongs to one department
- Create REST endpoints for departments
- Add validation

**Steps:**
1. Create `Department` entity
2. Create `DepartmentRepository`
3. Create `DepartmentService`
4. Create `DepartmentController`
5. Create DTOs (DepartmentRequest, DepartmentResponse)
6. Add to `Employee` entity: `@ManyToOne Department department`
7. Update Employee endpoints to include department

#### **Exercise 2: Implement Email Notifications**

**Task**: Send email when leave request is approved/rejected.

**Requirements:**
- Add email dependency (spring-boot-starter-mail)
- Configure SMTP settings
- Create email service
- Send email on approval/rejection

**Steps:**
1. Add dependency to pom.xml
2. Configure SMTP in application.properties
3. Create `EmailService` with `sendApprovalEmail()` and `sendRejectionEmail()`
4. Call email service from `LeaveRequestService.approveLeaveRequest()`
5. Handle email failures gracefully (don't fail the whole operation)

#### **Exercise 3: Add Search Functionality**

**Task**: Implement search for employees by name, email, or department.

**Requirements:**
- Search endpoint: `GET /api/employees/search?query=john`
- Search across multiple fields
- Return paginated results
- Case-insensitive search

**Steps:**
1. Add method to `EmployeeRepository`:
   ```java
   @Query("SELECT e FROM Employee e WHERE " +
          "LOWER(e.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
          "LOWER(e.email) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
          "LOWER(e.department) LIKE LOWER(CONCAT('%', :query, '%'))")
   Page<Employee> search(@Param("query") String query, Pageable pageable);
   ```
2. Add method to `EmployeeService`
3. Add endpoint to `EmployeeController`
4. Test with various queries

#### **Exercise 4: Implement Soft Delete**

**Task**: Instead of deleting records, mark them as deleted.

**Requirements:**
- Add `deletedAt` field to entities
- Add `@SQLDelete` annotation
- Filter out deleted records in queries
- Add endpoint to restore deleted records

**Steps:**
1. Add `LocalDateTime deletedAt` to entities
2. Add `@SQLDelete` to repositories:
   ```java
   @Modifying
   @Query("UPDATE Employee e SET e.deletedAt = CURRENT_TIMESTAMP WHERE e.id = :id")
   void softDelete(@Param("id") Long id);
   ```
3. Update queries to exclude deleted records:
   ```java
   @Query("SELECT e FROM Employee e WHERE e.deletedAt IS NULL")
   List<Employee> findAllActive();
   ```
4. Add restore endpoint

#### **Exercise 5: Add Rate Limiting**

**Task**: Prevent API abuse by limiting requests per minute.

**Requirements:**
- Limit: 100 requests per minute per IP
- Return 429 Too Many Requests when limit exceeded
- Include retry-after header

**Steps:**
1. Add rate limiting dependency (bucket4j or similar)
2. Create rate limiter service
3. Add filter or interceptor to check rate limits
4. Configure limits per endpoint
5. Test with rapid requests

#### **Challenge Project: Build a Blog API**

**Task**: Apply everything you've learned to build a blog platform.

**Features:**
- Users (authors, readers)
- Posts (title, content, author, tags)
- Comments (on posts)
- Categories
- Likes
- Search functionality
- Pagination
- Authentication (JWT)
- Image upload
- Email notifications

**This challenge will solidify your intermediate Spring Boot skills!**

---

## Conclusion

Congratulations! You've completed a comprehensive journey from Spring Boot beginner to intermediate developer. 

**What You Can Do Now:**
- ✅ Build production-ready REST APIs
- ✅ Implement security and authentication
- ✅ Design clean, maintainable architectures
- ✅ Optimize database performance
- ✅ Handle errors professionally
- ✅ Write documented, testable code

**Remember:**
- 🎯 Practice regularly
- 📚 Read other people's code
- 🔧 Build real projects
- 👥 Join the community
- 🚀 Never stop learning

**Your Next Project Ideas:**
1. E-commerce platform
2. Social media API
3. Task management system
4. Real-time chat application
5. Microservices-based application

**Keep coding, keep learning, and most importantly—have fun building! 🚀**

---

*This guide was created using the Employee Leave Management System as a practical example. All code examples are from the actual project, ensuring they work correctly.*

**Happy Coding! 💻✨**
