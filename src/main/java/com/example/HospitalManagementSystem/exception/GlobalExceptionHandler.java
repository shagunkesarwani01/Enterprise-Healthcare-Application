package com.example.HospitalManagementSystem.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;

// This makes our API from "it works" to "production-ready and enterprise-secure."
// This class acts as a global interceptor. Whenever any controller throws an exception,
// this class catches it before it reaches the user, repackages it into our clean ErrorResponse format, and sends it back safely.

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)      // Triggered when a requested item (like a specific Patient or Doctor ID) does not exist in the database.
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex, WebRequest request) {
        log.warn("Resource not found: {}", ex.getMessage());

        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(),
                ex.getMessage(),
                request.getDescription(false).replace("uri=", ""),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);       // return 404
    }

    // Handles the cases where an RBAC @PreAuthorize check fails
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException ex, WebRequest request) {
        log.warn("Access denied: {}", ex.getMessage());

        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                HttpStatus.FORBIDDEN.getReasonPhrase(),
                "You do not have the required permissions to access this endpoint.",
                request.getDescription(false).replace("uri=", ""),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);           // return 403
    }

    // A catch-all for any unhandled exceptions to prevent stack trace leaks
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(Exception ex, WebRequest request) {
        log.error("An unexpected error occurred: ", ex);

        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                "An unexpected internal error occurred. Please try again later.",
                request.getDescription(false).replace("uri=", ""),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);       // return 500
    }
}

/*
1. ResourceNotFoundException
@ExceptionHandler(ResourceNotFoundException.class)

 - Throughout our Service layer, we used .orElseThrow(() -> new ResourceNotFoundException(...)).

 - Our Solution: This method ensures that whenever a requested ID (like a patient or doctor ID) doesn't exist in the database,
 the API returns a proper 404 Not Found status instead of crashing with a 500 error.

2. The RBAC Guard (AccessDeniedException)
@ExceptionHandler(AccessDeniedException.class)

 - Remember those @PreAuthorize("hasRole('ADMIN')") annotations you put on your controllers?
 If a Patient tries to hit the Admin's "Delete Doctor" endpoint, Spring Security throws an AccessDeniedException.

 - Our Solution: This method catches that specific rejection and gracefully returns a 403 Forbidden status with a polite but firm message.

3. Catch-All Exception
@ExceptionHandler(Exception.class)

 - This is the most critical method for application security.
 If a database goes down, or a null pointer exception occurs, Spring usually sends a raw HTML stack trace to the frontend.
 Hackers use these stack traces to understand your database structure and framework versions.

 - Our Solution: You are logging the actual error to your internal server logs (log.error) so your developers can fix it,
 but you are intentionally hiding the details from the user by returning a generic "An unexpected internal error occurred." message.
 This is a perfect security practice.

4. Smart URI Formatting
request.getDescription(false).replace("uri=", "")

 - The getDescription(false) method usually returns a string like "uri=/api/v1/patient/123".
 By chaining .replace("uri=", ""), you are cleaning up the string so the frontend just receives the clean path: "/api/v1/patient/123".
 It is a small detail, but it shows great attention to UX.
 */