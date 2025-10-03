package com.concepts.learning_spring.university.dto;

import com.concepts.learning_spring.university.entity.Enrollment;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "DTO for enrollment operations")
public class EnrollmentRequestDTO {

    @NotNull(message = "Course ID is required")
    @Schema(description = "ID of the course to enroll in", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID courseId;

    @Schema(description = "Enrollment status", example = "ACTIVE")
    @Builder.Default
    private Enrollment.EnrollmentStatus status = Enrollment.EnrollmentStatus.ACTIVE;
}
