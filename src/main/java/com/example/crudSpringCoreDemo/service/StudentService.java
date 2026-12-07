package com.example.crudSpringCoreDemo.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.example.crudSpringCoreDemo.dto.CreateStudentRequestDto;
import com.example.crudSpringCoreDemo.dto.CreateStudentResponseDto;
import com.example.crudSpringCoreDemo.dto.UpdateStudentRequestDto;
import com.example.crudSpringCoreDemo.dto.UpdateStudentResponseDto;
import com.example.crudSpringCoreDemo.entity.Student;
import com.example.crudSpringCoreDemo.exception.DuplicateResourceException;
import com.example.crudSpringCoreDemo.exception.ResourceNotFoundException;
import com.example.crudSpringCoreDemo.repository.StudentRepository;

import org.springframework.stereotype.Service;

// Marks this class as a Spring service component.
// Spring detects it and makes it available for dependency injection.
@Service
public class StudentService
{
    // Repository used to perform database operations for Student entities.
    private StudentRepository studentRepository;

    // Constructor injection: Spring provides the StudentRepository object.
    public StudentService(StudentRepository studentRepository)
    {
        this.studentRepository = studentRepository;
    }

    // Creates a student using the data received in the request DTO.
    public CreateStudentResponseDto createStudent(CreateStudentRequestDto studentReqDto)
    {
        // Convert the request DTO into a Student entity.
        Student student = mapToEntity(studentReqDto);

        // Check whether a student with this email already exists.
        // If it does, throw a custom exception to prevent duplicate email records.
        if(emailExists(student))
        {
            throw new DuplicateResourceException("Student with emailid" + student.getEmail() + " already exists");
        }

        // Save the Student entity to the database.
        // The saved entity contains database-generated values, such as its ID.
        Student studentResp = studentRepository.save(student);

        // Convert the saved entity into a response DTO and return it.
        return mapToDto(studentResp);
    }

    // Retrieves a student using their ID.
    public CreateStudentResponseDto getStudent(Long id)
    {
        // Find the student by ID.
        // If no student is found, throw ResourceNotFoundException.
        Student studentResp = studentRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student with id " + id + " not found "));

        // Convert the retrieved Student entity into a response DTO.
        return mapToDto(studentResp);
    }

    // Retrieves all students whose deleted field is false.
    public List<CreateStudentResponseDto> getAllStudent() {

        // Fetch all non-soft-deleted students from the database.
        List<Student> studentList =
                studentRepository.findByDeletedIsFalse();

        // Create a list to store the response DTOs.
        List<CreateStudentResponseDto> responseList = new ArrayList<>();

        // Go through each Student entity in the retrieved list.
        for (Student student : studentList) {
            // Convert the current Student entity into a response DTO.
            CreateStudentResponseDto responseDto = mapToDto(student);

            // Add the converted DTO to the response list.
            responseList.add(responseDto);
        }

        // Return the list containing all student response DTOs.
        return responseList;
    }

    // Updates an existing student, provided the student is not soft-deleted.
    // Receives the student's ID and the fields to update in the request DTO.
    public UpdateStudentResponseDto updateStudent(Long id, UpdateStudentRequestDto StudentReq)
    {
        // Find the student by ID, excluding soft-deleted students.
        // If no matching student is found, throw ResourceNotFoundException.
        Student existingStudent = studentRepository
                .findByIdAndDeletedIsFalse(id)
                .orElseThrow(()->new ResourceNotFoundException("Student with id " + id + " not found to update"));

        // Update the student's fields using values from the request DTO.
        existingStudent.setName(StudentReq.getName());
        existingStudent.setRollno(StudentReq.getRollno());
        existingStudent.setSubject(StudentReq.getSubject());
        existingStudent.setAge(StudentReq.getAge());

        // Ensure the student is marked as not deleted.
        existingStudent.setDeleted(false);

        // Update the timestamp to record when the student was last modified.
        existingStudent.setUpdatedAt(LocalDateTime.now());

        // Save the updated Student entity to the database.
        Student savedStudent = studentRepository.save(existingStudent);

        // Convert the saved entity into an update response DTO and return it.
        return mapToUpdateDto(savedStudent);
    }

    // Permanently deletes a student from the database using their ID.
    public void deleteStudent(Long id)
    {
        // Find the student by ID.
        // If no student is found, throw ResourceNotFoundException.
        Student studentToBeDeleted = studentRepository
                .findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Student with id " + id + " not found to delete"));

        // Permanently delete the retrieved Student entity.
        studentRepository.delete(studentToBeDeleted);
    }

    // Soft-deletes a student by setting their deleted field to true.
    // The student record remains in the database.
    public void deleteStudentSoftly(Long id)
    {
        // Find the student by ID, excluding students already soft-deleted.
        // If no matching student is found, throw ResourceNotFoundException.
        Student studentToBeDeleted = studentRepository
                .findByIdAndDeletedIsFalse(id)
                .orElseThrow(()-> new ResourceNotFoundException("Student with id " + id + " not found to soft delete"));;

        // Mark the student as soft-deleted.
        studentToBeDeleted.setDeleted(true);

        // Save the updated entity so the deleted status is persisted.
        studentRepository.save(studentToBeDeleted);
    }

    // Converts a CreateStudentRequestDto into a Student entity.
    private Student mapToEntity(CreateStudentRequestDto studentReqDto)
    {
        // Create a new Student entity.
        Student student  = new Student();

        // Copy the request DTO values into the entity.
        student.setName(studentReqDto.getName());
        student.setAge(studentReqDto.getAge());
        student.setEmail(studentReqDto.getEmail());
        student.setRollno(studentReqDto.getRollno());
        student.setSubject(studentReqDto.getSubject());

        // Set the creation and last-updated timestamps.
        student.setCreatedAt(LocalDateTime.now());
        student.setUpdatedAt(LocalDateTime.now());

        // Mark the new student as not deleted.
        student.setDeleted(false);

        // Return the populated Student entity.
        return student;
    }

    // Converts a Student entity into a CreateStudentResponseDto.
    private CreateStudentResponseDto mapToDto(Student student)
    {
        // Create a response DTO.
        CreateStudentResponseDto responseDto = new CreateStudentResponseDto();

        // Copy the entity's data into the response DTO.
        responseDto.setId(student.getId());
        responseDto.setName(student.getName());
        responseDto.setAge(student.getAge());
        responseDto.setEmail(student.getEmail());
        responseDto.setRollno(student.getRollno());
        responseDto.setSubject(student.getSubject());

        // Set the response message and timestamps.
        responseDto.setMessage("Student saved Successfully");
        responseDto.setCreatedAt(student.getCreatedAt());
        responseDto.setUpdatedAt((student.getUpdatedAt()));

        // Return the populated response DTO.
        return responseDto;
    }

    // Converts a Student entity into an UpdateStudentResponseDto.
    private UpdateStudentResponseDto mapToUpdateDto(Student student)
    {
        // Create an update response DTO.
        UpdateStudentResponseDto responseDto = new UpdateStudentResponseDto();

        // Copy the entity's data into the response DTO.
        responseDto.setId(student.getId());
        responseDto.setName(student.getName());
        responseDto.setAge(student.getAge());
        responseDto.setEmail(student.getEmail());
        responseDto.setRollno(student.getRollno());
        responseDto.setSubject(student.getSubject());

        // Set the response message and last-updated timestamp.
        responseDto.setMessage("Student saved Successfully");
        responseDto.setUpdatedAt((student.getUpdatedAt()));

        // Return the populated update response DTO.
        return responseDto;
    }

    // Checks whether a student with the given email already exists.
    private boolean emailExists(Student student)
    {
        // existsByEmail() is a custom Spring Data JPA repository method.
        // It returns true if a student with this email exists; otherwise, false.
        return studentRepository.existsByEmail(student.getEmail());
    }
}
