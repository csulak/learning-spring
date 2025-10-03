package com.concepts.learning_spring.university.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "DTO for student response")
public class StudentResponseDTO {

    @Schema(description = "Unique identifier of the student", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID id;

    @Schema(description = "Name of the student", example = "John Doe")
    private String studentName;

    @Schema(description = "Email of the student", example = "john.doe@university.edu")
    private String studentEmail;

    @Schema(description = "List of enrolled courses")
    private Set<EnrollmentResponseDTO> enrollments;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}
