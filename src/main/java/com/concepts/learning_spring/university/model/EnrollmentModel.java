package com.concepts.learning_spring.university.model;

import com.concepts.learning_spring.university.entity.Enrollment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnrollmentModel {
    
    private UUID id;
    private StudentModel student;
    private CourseModel course;
    private LocalDateTime enrollmentDate;
    private Enrollment.EnrollmentStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private UUID updatedBy;
}
