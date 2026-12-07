package com.example.crudSpringCoreDemo.exception;

// Custom unchecked exception used when the requested resource,
// such as a student, cannot be found.
public class ResourceNotFoundException extends RuntimeException
{
    // Constructor receives the message describing what was not found.
    public ResourceNotFoundException(String message)
    {
        // Pass the message to RuntimeException so it can be retrieved
        // later using ex.getMessage().
        super(message);
    }
}
