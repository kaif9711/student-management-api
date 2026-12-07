package com.example.crudSpringCoreDemo.controller;

import java.util.List;

import com.example.crudSpringCoreDemo.dto.CreateStudentRequestDto;
import com.example.crudSpringCoreDemo.dto.CreateStudentResponseDto;
import com.example.crudSpringCoreDemo.dto.UpdateStudentRequestDto;
import com.example.crudSpringCoreDemo.dto.UpdateStudentResponseDto;
import com.example.crudSpringCoreDemo.entity.Student;
import com.example.crudSpringCoreDemo.service.StudentService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

// Marks this class as a REST controller.
// Methods return data directly in the HTTP response body, usually as JSON.
@RestController

// All endpoints in this controller start with /api/student.
@RequestMapping("api/student")
public class StudentController
{

    // Service layer used by the controller to perform student-related operations.
    private StudentService studentService;

    // Constructor injection: Spring provides the StudentService object.
    public StudentController(StudentService studentService)
    {
        this.studentService = studentService;
    }

    // Handles POST requests to /api/student.
    @PostMapping

    // ResponseEntity is used to explicitly specify the HTTP status code and response body.
    // @RequestBody uses Jackson to convert the incoming JSON request into a DTO object.
    // @Valid triggers validation annotations defined in CreateStudentRequestDto.
    public ResponseEntity<CreateStudentResponseDto> createStudent(@Valid @RequestBody CreateStudentRequestDto studentRequestDto)
    {
        // Pass the request DTO to the service to create and save the student.
        // Store the service's response DTO in createdStudent.
        CreateStudentResponseDto createdStudent = studentService.createStudent(studentRequestDto);

        // Return HTTP 201 CREATED along with the created student's response DTO.
        return new ResponseEntity<>(createdStudent, HttpStatus.CREATED);
    }

    // Handles GET requests to /api/student/{id}.
    @GetMapping("/{id}")

    // @PathVariable takes the id value from the URL path.
    public ResponseEntity<CreateStudentResponseDto> getStudent(@PathVariable Long id)
    {
        // Ask the service to find the student with the given ID and convert it to a response DTO.
        CreateStudentResponseDto studentResp = studentService.getStudent(id);

        // Return HTTP 200 OK along with the student's response DTO.
        return ResponseEntity.ok(studentResp);
    }

    // Handles GET requests to /api/student.
    @GetMapping

    // No ID is required because this endpoint retrieves all students.
    // A List is returned because multiple student response DTOs may be returned.
    public ResponseEntity<List<CreateStudentResponseDto>> getAllStudent()
    {
        // Get the list of student response DTOs from the service.
        List<CreateStudentResponseDto> studentList = studentService.getAllStudent();

        // Return HTTP 200 OK along with the list of students.
        return ResponseEntity.ok(studentList);
    }

    // Handles PUT requests to /api/student?id={id}.
    @PutMapping

    // @RequestParam gets the ID from the query string.
    // @RequestBody converts the incoming JSON into an UpdateStudentRequestDto.
    public ResponseEntity<UpdateStudentResponseDto> updateStudent(@RequestParam Long id, @RequestBody UpdateStudentRequestDto studentReq)
    {
        // Pass the ID and update request DTO to the service.
        // Store the updated student's response DTO in studentResp.
        UpdateStudentResponseDto studentResp = studentService.updateStudent(id, studentReq);

        // Return HTTP 200 OK along with the updated student's response DTO.
        return ResponseEntity.ok(studentResp);
    }

    // Handles DELETE requests to /api/student?id={id}.
    @DeleteMapping

    // The ID is received as a query parameter.
    // This endpoint deletes the student with the specified ID.
    public ResponseEntity<String> deleteStudent(@RequestParam Long id)
    {
        // Ask the service to delete the student with the given ID.
        studentService.deleteStudent(id);

        // Return HTTP 204 NO CONTENT, indicating the request succeeded with no response body.
        return ResponseEntity.noContent().build();
    }

    // Handles PATCH requests to /api/student/delete-soft.
    // PATCH is used because this operation changes the student's deleted field.
    @PatchMapping("/delete-soft")

    // The ID is received as a query parameter.
    public ResponseEntity<String> deleteStudentSoftly(@RequestParam Long id)
    {
        // Ask the service to soft-delete the student by updating its deleted field.
        studentService.deleteStudentSoftly(id);

        // Return HTTP 204 NO CONTENT, indicating the request succeeded with no response body.
        return ResponseEntity.noContent().build();
    }

    //@PatchMapping ("/jwdjhb

}
