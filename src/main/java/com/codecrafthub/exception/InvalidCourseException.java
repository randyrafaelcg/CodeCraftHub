package com.codecrafthub.exception;

/**
 * Custom exception thrown when a course has invalid or missing data.
 * 
 * For example: missing name, empty description, or an invalid status value.
 */
public class InvalidCourseException extends RuntimeException {

    public InvalidCourseException(String message) {
        super(message);
    }
}
