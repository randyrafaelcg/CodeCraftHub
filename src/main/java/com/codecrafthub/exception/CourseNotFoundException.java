package com.codecrafthub.exception;

/**
 * Custom exception thrown when a course with a given ID is not found.
 * 
 * Extending RuntimeException means this is an "unchecked" exception —
 * you don't have to declare it with "throws" in method signatures.
 */
public class CourseNotFoundException extends RuntimeException {

    public CourseNotFoundException(Long id) {
        // Pass a descriptive message to the parent RuntimeException class
        super("Course not found with id: " + id);
    }
}
