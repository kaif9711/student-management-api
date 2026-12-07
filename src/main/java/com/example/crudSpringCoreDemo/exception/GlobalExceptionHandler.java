package com.example.crudSpringCoreDemo.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import com.example.crudSpringCoreDemo.dto.ExceptionResponseDto;
import com.example.crudSpringCoreDemo.dto.ValidationExceptionResponseDto;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

// Applies exception handling across the application's REST controllers.
// Converts exceptions into appropriate HTTP responses.
@RestControllerAdvice
public class GlobalExceptionHandler
{
    // Handles cases where the requested resource, such as a student, does not exist.
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ExceptionResponseDto> handleResourceNotFoundException(ResourceNotFoundException ex, HttpServletRequest request)
    {
        // Create the response body with the current time, HTTP status, error message,
        // and the URI of the request that caused the exception.
        ExceptionResponseDto exceptionResponseDto = new ExceptionResponseDto(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI()
        );

        // Return the response with HTTP status 404 (Not Found).
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(exceptionResponseDto);
    }

    // Handles cases where a resource already exists, such as a duplicate student email.
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ExceptionResponseDto> handleDuplicateResourceException(DuplicateResourceException ex, HttpServletRequest request)
    {
        // Create the response body with the current time, HTTP status, error message,
        // and the URI of the request that caused the exception.
        ExceptionResponseDto exceptionResponseDto = new ExceptionResponseDto(
                LocalDateTime.now(),
                HttpStatus.CONFLICT.value(),
                HttpStatus.CONFLICT.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI()
        );

        // Return the response with HTTP status 409 (Conflict).
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(exceptionResponseDto);
    }

    // Handles validation failures, such as when a request DTO fails @Valid checks.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationExceptionResponseDto> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex, HttpServletRequest request)
    {
        // Store each invalid field and its corresponding validation error message.
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> fieldErrors.put(error.getField(), error.getDefaultMessage()));

        // Create the response body, including the details of all field validation errors.
        ValidationExceptionResponseDto exceptionResponse = new ValidationExceptionResponseDto(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI(),
                fieldErrors
        );

        // Return the response with HTTP status 400 (Bad Request).
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(exceptionResponse);
    }


    // Handles runtime exceptions that are not handled by the more specific handlers above.
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ExceptionResponseDto> handleRuntimeException(RuntimeException ex, HttpServletRequest request)
    {
        // Create the response body with the current time, HTTP status, error message,
        // and the URI of the request that caused the exception.
        ExceptionResponseDto exceptionResponseDto = new ExceptionResponseDto(
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI()
        );

        // Return the response with HTTP status 500 (Internal Server Error).
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(exceptionResponseDto);
    }

    // Handles exceptions that are not matched by any more specific exception handler.
    @ExceptionHandler
    public ResponseEntity<ExceptionResponseDto>handleGenericException(Exception ex, HttpServletRequest request)
    {
        // Create the response body with the current time, HTTP status, error message,
        // and the URI of the request that caused the exception.
        ExceptionResponseDto exceptionResponseDto = new ExceptionResponseDto(
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI()
        );

        // Return the response with HTTP status 500 (Internal Server Error).
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(exceptionResponseDto);
    }
}
