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
import com.example.crudSpringCoreDemo.repository.StudentRepository;

import org.springframework.stereotype.Service;

@Service
public class StudentService
{
    private StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository)
    {
        this.studentRepository = studentRepository;
    }

    //used ofr @PostMapping
    public CreateStudentResponseDto createStudent(CreateStudentRequestDto studentReqDto)
    {
        Student student = mapToEntity(studentReqDto);

        student.setCreatedAt(LocalDateTime.now());
        student.setUpdatedAt(LocalDateTime.now());

        Student studentResp = studentRepository.save(student);

        return mapToDto(studentResp);

    }


    //@GetMapping
    //select*from student where id and delete = false
    public CreateStudentResponseDto getStudent(Long id)
    {
        // calls studentRepository findById(id) method to find the id specific student
        //optional used if id is present
        Optional<Student> studentResp = studentRepository.findByIdAndDeletedIsFalse(id);
        //if the id specific student is present , then get
        if (studentResp.isPresent())
        {
            return mapToDto(studentResp.get());
        }
        //else return null
        return null;
    }


    //select * from students where Delete = false;
    public List<CreateStudentResponseDto> getAllStudent() {

        // find all the student whose delete = false
        List<Student> studentList =
                studentRepository.findByDeletedIsFalse();

        //create a new arraylist of responseDto to store the response of all students
        List<CreateStudentResponseDto> responseList = new ArrayList<>();

        //storing the response of all students in arraylist
        for (Student student : studentList) {
            CreateStudentResponseDto responseDto = mapToDto(student);
            responseList.add(responseDto);
        }

        return responseList;
    }



    //Update * from student where id and delete = false ( to update non-soft deleted student objects)
    // tales two paramater id and Student StudentReq(since we need to update the Student Object)
    public UpdateStudentResponseDto updateStudent(Long id, UpdateStudentRequestDto StudentReq)
    {
        // calls studentRepository findById(id) method to check if the id specific Student is present
        Optional<Student> existingStudent = studentRepository.findByIdAndDeletedIsFalse(id);
        //if empty , return null
        if (existingStudent.isEmpty())
        {
            return null;
        }
        // else, edit/set new Id specific Student Object records
        Student studentToSave = existingStudent.get();

        studentToSave.setName(StudentReq.getName());
        studentToSave.setRollno(StudentReq.getRollno());
        studentToSave.setSubject(StudentReq.getSubject());
        studentToSave.setAge(StudentReq.getAge());
        // then save it again
        studentToSave.setDeleted(false);
        studentToSave.setUpdatedAt(LocalDateTime.now());
        Student savedStudent = studentRepository.save(studentToSave);
        return mapToUpdateDto(savedStudent);

    }
    //delete * from student where id
    public Boolean deleteStudent(Long id)
    {
        // calls studentRepository existsById(id) method to check if the id specific Student is present
        Boolean isStudent = studentRepository.existsById(id);
        if (!isStudent)
            return false;
        // then delete
        studentRepository.deleteById(id);
        return true;
    }


    //softdelete * from Student where id
    public Boolean deleteStudentSoftly(Long id)
    {
        // first we will get the student with id and whose Deleted = false;
        Optional<Student> existingStudent = studentRepository.findByIdAndDeletedIsFalse(id);
        // check if its empty
        if(existingStudent.isEmpty())
        {
            return null;
        }
        //else, we will get it and save the student into studentToSave
        Student studentToSave = existingStudent.get();
        //now we change the setDelete to true(basically soft delete)
        studentToSave.setDeleted(true);
        //and save
        studentRepository.save(studentToSave);

        return true;
    }

    private Student mapToEntity(CreateStudentRequestDto studentReqDto)
    {
        Student student  = new Student();

        student.setName(studentReqDto.getName());
        student.setAge(studentReqDto.getAge());
        student.setEmail(studentReqDto.getEmail());
        student.setRollno(studentReqDto.getRollno());
        student.setSubject(studentReqDto.getSubject());



        student.setDeleted(false);
        return student;
    }

    private CreateStudentResponseDto mapToDto(Student student)
    {
        CreateStudentResponseDto responseDto = new CreateStudentResponseDto();

        responseDto.setId(student.getId());
        responseDto.setName(student.getName());
        responseDto.setAge(student.getAge());
        responseDto.setEmail(student.getEmail());
        responseDto.setRollno(student.getRollno());
        responseDto.setSubject(student.getSubject());
        responseDto.setMessage("Student saved Successfully");
        responseDto.setCreatedAt(student.getCreatedAt());
        responseDto.setUpdatedAt((student.getUpdatedAt()));

        return responseDto;
    }

    private UpdateStudentResponseDto mapToUpdateDto(Student student)
    {
        UpdateStudentResponseDto responseDto = new UpdateStudentResponseDto();

        responseDto.setId(student.getId());
        responseDto.setName(student.getName());
        responseDto.setAge(student.getAge());
        responseDto.setEmail(student.getEmail());
        responseDto.setRollno(student.getRollno());
        responseDto.setSubject(student.getSubject());
        responseDto.setMessage("Student saved Successfully");
        responseDto.setUpdatedAt((student.getUpdatedAt()));

        return responseDto;
    }
}
