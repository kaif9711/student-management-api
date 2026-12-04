# Student Management API

A RESTful Student Management API built with **Java** and **Spring Boot**. It supports creating, retrieving, updating, and deleting student records using a layered architecture and Spring Data JPA.

## Features

- Create a student record
- Retrieve a student by ID
- Retrieve all active student records
- Update student details
- Permanently delete a student record
- Soft-delete a student record
- Use request and response DTOs to structure API data
- Validate selected fields when creating a student
- Track creation and update timestamps

## Tech Stack

- Java
- Spring Boot
- Spring MVC
- Spring Data JPA
- Jakarta Validation
- MySQL *(configure your database as required)*

## Project Structure

```text
src/main/java/com/example/crudSpringCoreDemo/
├── controller/
│   └── StudentController.java
├── service/
│   └── StudentService.java
├── repository/
│   └── StudentRepository.java
├── entity/
│   └── Student.java
└── dto/
    ├── CreateStudentRequestDto.java
    ├── CreateStudentResponseDto.java
    ├── UpdateStudentRequestDto.java
    └── UpdateStudentResponseDto.java
```

## API Endpoints

Base path: `/api/student`

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/student/create` | Create a student |
| `GET` | `/api/student/get?id={id}` | Retrieve a student by ID |
| `GET` | `/api/student/getAll` | Retrieve all active students |
| `PUT` | `/api/student/update?id={id}` | Update a student |
| `DELETE` | `/api/student/delete?id={id}` | Permanently delete a student |
| `PATCH` | `/api/student/delete-soft?id={id}` | Soft-delete a student |

### Create a Student

**Request**

```http
POST /api/student/create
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

The create request validates the name, age, email, roll number, and subject. The name must be 2–50 characters, the age must be at least 18, and the email must be valid.

### Get a Student by ID

```http
GET /api/student/get?id=1
```

Returns the student if found and not soft-deleted. Returns `404 Not Found` if no matching active student exists.

### Get All Students

```http
GET /api/student/getAll
```

Returns a list of active students. Returns `404 Not Found` if the list is empty.

### Update a Student

```http
PUT /api/student/update?id=1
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

Updates the student’s name, age, roll number, and subject. Returns `404 Not Found` if the student does not exist or has been soft-deleted.

### Permanently Delete a Student

```http
DELETE /api/student/delete?id=1
```

Permanently removes the student record from the database.

### Soft-Delete a Student

```http
PATCH /api/student/delete-soft?id=1
```

Marks the student as deleted instead of removing the database record. Soft-deleted students are excluded from the get-by-ID and get-all operations.

## Data Model

The `Student` entity contains:

| Field | Description |
|---|---|
| `id` | Auto-generated primary key |
| `name` | Student name |
| `age` | Student age |
| `email` | Student email address |
| `rollno` | Student roll number |
| `subject` | Student subject |
| `deleted` | Indicates whether the record is soft-deleted |
| `createdAt` | Record creation timestamp |
| `updatedAt` | Last update timestamp |

## Architecture

The application follows a Controller–Service–Repository structure:

- **Controller:** Defines REST endpoints and handles HTTP requests and responses.
- **Service:** Contains the student-management logic and maps between entities and DTOs.
- **Repository:** Uses Spring Data JPA to perform database operations.
- **Entity:** Represents the student record stored in the database.
- **DTOs:** Separate incoming request data from API response data.

## Running the Project

1. Clone the repository:

   ```bash
   git clone https://github.com/kaif9711/student-management-api.git
   cd student-management-api
   ```

2. Configure your database connection in `src/main/resources/application.properties`. Use your own database name, username, and password.

3. Ensure the required database and tables are configured for the project’s JPA settings.

4. Run the application from your IDE, or use the Maven wrapper if it is included in the repository.

5. Send requests to the endpoints listed above using Postman or another API client.

## Future Improvements

- Add validation to update requests
- Improve consistent error responses
- Add API documentation with Swagger/OpenAPI
- Add automated tests

