package com.codecrafthub.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for the entire application.
 * 
 * @RestControllerAdvice catches exceptions thrown by ANY controller
 * and converts them into clean JSON error responses instead of ugly stack traces.
 * 
 * Without this, Spring would return a default "Whitelabel Error Page" or
 * a generic JSON error — not very helpful for API consumers.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles CourseNotFoundException — returns 404 Not Found.
     */
    @ExceptionHandler(CourseNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleCourseNotFound(CourseNotFoundException ex) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /**
     * Handles InvalidCourseException — returns 400 Bad Request.
     */
    @ExceptionHandler(InvalidCourseException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidCourse(InvalidCourseException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /**
     * Handles any unexpected exception — returns 500 Internal Server Error.
     * This is a safety net so the API never leaks raw stack traces.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneral(Exception ex) {
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred: " + ex.getMessage());
    }

    /**
     * Helper method to build a consistent error response body.
     * 
     * Example JSON response:
     * {
     *   "timestamp": "2026-04-03T16:00:00",
     *   "status": 404,
     *   "error": "Not Found",
     *   "message": "Course not found with id: 99"
     * }
     */
    private ResponseEntity<Map<String, Object>> buildErrorResponse(HttpStatus status, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return new ResponseEntity<>(body, status);
    }
}
