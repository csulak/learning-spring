package com.concepts.learning_spring.university.dto;

import com.concepts.learning_spring.university.entity.Enrollment;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "DTO for enrollment response")
public class EnrollmentResponseDTO {

    @Schema(description = "Unique identifier of the enrollment", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID id;

    @Schema(description = "Student information")
    private StudentBasicDTO student;

    @Schema(description = "Course information")
    private CourseBasicDTO course;

    @Schema(description = "Enrollment date")
    private LocalDateTime enrollmentDate;

    @Schema(description = "Enrollment status")
    private Enrollment.EnrollmentStatus status;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Basic student information")
    public static class StudentBasicDTO {
        @Schema(description = "Student ID")
        private UUID id;
        
        @Schema(description = "Student name")
        private String studentName;
        
        @Schema(description = "Student email")
        private String studentEmail;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Basic course information")
    public static class CourseBasicDTO {
        @Schema(description = "Course ID")
        private UUID id;
        
        @Schema(description = "Course name")
        private String courseName;
    }
}
