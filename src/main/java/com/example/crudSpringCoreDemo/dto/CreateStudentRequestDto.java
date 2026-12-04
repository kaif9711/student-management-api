package com.example.crudSpringCoreDemo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateStudentRequestDto
{
    @NotBlank(message = "Name cannot be null/empty or blank")
    @Size(min = 2, max = 50, message = "Student name must be between 2 to 50 characters long")
    private String name;

    @NotNull(message = "Age is required")
    @Min(value = 18, message = "Student must be atleast 18 y/o")
    private Integer age;

    @NotBlank(message = "Student email cannot be empty")
    @Email(message = "Student email must be valid")
    private String email;

    @NotNull(message = "Roll is required")
    private Integer rollno;

    @NotBlank(message = "Subject is required")
    private String subject;


    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public int getAge()
    {
        return age;
    }

    public void setAge(int age)
    {
        this.age = age;
    }

    public String getEmail()
    {
        return email;
    }

    public void setEmail(String email)
    {
        this.email = email;
    }

    public int getRollno()
    {
        return rollno;
    }

    public void setRollno(int rollno)
    {
        this.rollno = rollno;
    }

    public String getSubject()
    {
        return subject;
    }

    public void setSubject(String subject)
    {
        this.subject = subject;
    }
}
