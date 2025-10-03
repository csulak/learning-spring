package com.concepts.learning_spring.university.exception;

import java.util.UUID;

public class CourseNotFoundException extends RuntimeException {
    
    public CourseNotFoundException(String message) {
        super(message);
    }
    
    public CourseNotFoundException(UUID courseId) {
        super("Course not found with ID: " + courseId);
    }
    
    public CourseNotFoundException(String field, String value) {
        super("Course not found with " + field + ": " + value);
    }
}
