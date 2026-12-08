# Student Management API

A RESTful **Student Management API** built with **Java 21** and **Spring Boot 4**. It provides CRUD operations for student records and is structured to demonstrate:

- A clean **Controller → Service → Repository** layered architecture
- The **DTO pattern** (separate request/response objects instead of exposing the entity)
- **Bean Validation** on incoming requests
- **Centralized exception handling** with consistent JSON error responses
- **Soft delete** alongside permanent (hard) delete

---

## Features

- Create a student (with field validation and duplicate-email check)
- Get a student by ID
- List all active (non-soft-deleted) students
- Update a student's details
- Permanently delete a student
- Soft-delete a student (record is kept, flagged as `deleted`)
- Automatic `createdAt` / `updatedAt` timestamps
- Uniform error responses for 400, 404, 409 and 500

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Language |
| Spring Boot 4.1.2 | Application framework |
| Spring Web MVC | REST endpoints |
| Spring Data JPA / Hibernate | Persistence |
| Jakarta Bean Validation | Request validation |
| MySQL | Database |
| Maven (wrapper included) | Build tool |

## Project Structure

```text
src/main/java/com/example/crudSpringCoreDemo/
├── CrudSpringCoreDemoApplication.java      # Application entry point
├── controller/
│   └── StudentController.java              # REST endpoints
├── service/
│   └── StudentService.java                 # Business logic + DTO/entity mapping
├── repository/
│   └── StudentRepository.java              # Spring Data JPA repository
├── entity/
│   └── Student.java                        # JPA entity
├── dto/
│   ├── CreateStudentRequestDto.java        # Create request (validated)
│   ├── CreateStudentResponseDto.java       # Create / get response
│   ├── UpdateStudentRequestDto.java        # Update request
│   ├── UpdateStudentResponseDto.java       # Update response
│   ├── ExceptionResponseDto.java           # Standard error body
│   └── ValidationExceptionResponseDto.java # Validation error body
└── exception/
    ├── GlobalExceptionHandler.java         # @RestControllerAdvice
    ├── ResourceNotFoundException.java      # → 404
    └── DuplicateResourceException.java     # → 409
```

## Getting Started

### Prerequisites

- JDK 21+
- MySQL 8+ running locally (or reachable over the network)

### 1. Clone the repository

```bash
git clone https://github.com/kaif9711/student-management-api.git
cd student-management-api
```

### 2. Create the database

```sql
CREATE DATABASE student_db;
```

Tables are created automatically by Hibernate (`spring.jpa.hibernate.ddl-auto=update`).

### 3. Set the database environment variables

The app reads its database connection from environment variables, so no credentials are stored in the repo.

| Variable | Example |
|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/student_db` |
| `DB_USERNAME` | `root` |
| `DB_PASSWORD` | `your_password` |

**Windows (PowerShell)**

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/student_db"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your_password"
```

**macOS / Linux**

```bash
export DB_URL=jdbc:mysql://localhost:3306/student_db
export DB_USERNAME=root
export DB_PASSWORD=your_password
```

> In IntelliJ IDEA you can instead set these under **Run → Edit Configurations → Environment variables**.

### 4. Run the application

```bash
# macOS / Linux
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

The API starts on **http://localhost:8080**.

---

## API Reference

Base URL: `http://localhost:8080/api/student`

| Method | Endpoint | Description | Success |
|---|---|---|---|
| `POST` | `/api/student` | Create a student | `201 Created` |
| `GET` | `/api/student/{id}` | Get a student by ID | `200 OK` |
| `GET` | `/api/student` | List all active students | `200 OK` |
| `PUT` | `/api/student?id={id}` | Update a student | `200 OK` |
| `DELETE` | `/api/student?id={id}` | Permanently delete a student | `204 No Content` |
| `PATCH` | `/api/student/delete-soft?id={id}` | Soft-delete a student | `204 No Content` |

### Create a student

```http
POST /api/student
Content-Type: application/json
```

```json
{
  "name": "Aarav Sharma",
  "age": 20,
  "email": "aarav@example.com",
  "rollno": 101,
  "subject": "Computer Science"
}
```

**Validation rules**

| Field | Rule |
|---|---|
| `name` | Required, 2–50 characters |
| `age` | Required, minimum 18 |
| `email` | Required, valid email format, must be unique |
| `rollno` | Required |
| `subject` | Required |

**Response — `201 Created`**

```json
{
  "id": 1,
  "name": "Aarav Sharma",
  "age": 20,
  "email": "aarav@example.com",
  "rollno": 101,
  "subject": "Computer Science",
  "message": "Student saved Successfully",
  "createdAt": "2026-12-08T10:15:30.123",
  "updatedAt": "2026-12-08T10:15:30.123"
}
```

Returns `409 Conflict` if a student with the same email already exists.

### Get a student by ID

```http
GET /api/student/1
```

Returns the student, or `404 Not Found` if no student with that ID exists.

### List all students

```http
GET /api/student
```

Returns an array of all students that have **not** been soft-deleted (an empty array if there are none).

### Update a student

```http
PUT /api/student?id=1
Content-Type: application/json
```

```json
{
  "name": "Aarav Sharma",
  "age": 21,
  "rollno": 101,
  "subject": "Software Engineering"
}
```

Updates `name`, `age`, `rollno` and `subject` (email cannot be changed) and refreshes `updatedAt`.
Returns `404 Not Found` if the student doesn't exist or has been soft-deleted.

### Delete a student (permanent)

```http
DELETE /api/student?id=1
```

Removes the record from the database. Returns `404 Not Found` if the student doesn't exist.

### Soft-delete a student

```http
PATCH /api/student/delete-soft?id=1
```

Sets the student's `deleted` flag to `true`. The record stays in the database but is excluded from the list endpoint and can no longer be updated.
Returns `404 Not Found` if the student doesn't exist or is already soft-deleted.

---

## Error Responses

All errors are handled by `GlobalExceptionHandler` and return a consistent JSON body.

**Standard error (404 / 409 / 500)**

```json
{
  "timestamp": "2026-12-08T10:20:00.456",
  "statusCode": 404,
  "error": "Not Found",
  "message": "Student with id 99 not found ",
  "path": "/api/student/99"
}
```

**Validation error (400)**

```json
{
  "timestamp": "2026-12-08T10:21:00.789",
  "statusCode": 400,
  "error": "Bad Request",
  "message": "Validation failed for argument ...",
  "path": "/api/student",
  "fieldErrors": {
    "age": "Student must be atleast 18 y/o",
    "email": "Student email must be valid"
  }
}
```

| Status | When |
|---|---|
| `400 Bad Request` | Request body fails validation |
| `404 Not Found` | Student with the given ID doesn't exist |
| `409 Conflict` | Email already registered |
| `500 Internal Server Error` | Any other unexpected error |

## Data Model

| Field | Type | Description |
|---|---|---|
| `id` | `Long` | Auto-generated primary key |
| `name` | `String` | Student name |
| `age` | `int` | Student age |
| `email` | `String` | Student email (unique per student) |
| `rollno` | `int` | Roll number |
| `subject` | `String` | Subject |
| `deleted` | `boolean` | `true` if soft-deleted |
| `createdAt` | `LocalDateTime` | When the record was created |
| `updatedAt` | `LocalDateTime` | When the record was last updated |

## Future Improvements

- Add validation (`@Valid`) to update requests
- Exclude soft-deleted students from get-by-ID
- Return `400` instead of `500` for malformed JSON and `404` for unknown routes
- Add a database-level unique constraint on `email`
- Add pagination and sorting to the list endpoint
- Add Swagger / OpenAPI documentation
- Add unit and integration tests

## Author

**Mohammad Kaif** — [GitHub @kaif9711](https://github.com/kaif9711)
