package com.concepts.learning_spring.university.exception;

import java.util.UUID;

public class StudentNotFoundException extends RuntimeException {
    
    public StudentNotFoundException(String message) {
        super(message);
    }
    
    public StudentNotFoundException(UUID studentId) {
        super("Student not found with ID: " + studentId);
    }
    
    public StudentNotFoundException(String field, String value) {
        super("Student not found with " + field + ": " + value);
    }
}
