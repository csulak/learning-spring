package com.concepts.learning_spring.university.exception;

import java.util.UUID;

public class EnrollmentNotFoundException extends RuntimeException {
    
    public EnrollmentNotFoundException(String message) {
        super(message);
    }
    
    public EnrollmentNotFoundException(UUID studentId, UUID courseId) {
        super("Enrollment not found for student ID: " + studentId + " and course ID: " + courseId);
    }
}
