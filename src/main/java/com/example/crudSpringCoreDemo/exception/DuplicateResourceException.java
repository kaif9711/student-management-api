package com.example.crudSpringCoreDemo.exception;

// Custom unchecked exception used when a resource already exists,
// such as a student with an email address that is already registered.
public class DuplicateResourceException extends RuntimeException
{
    // Constructor receives the exception message.
    public DuplicateResourceException(String message)
    {
        // Pass the message to RuntimeException so it can be retrieved using ex.getMessage().
        super(message);
    }

}
