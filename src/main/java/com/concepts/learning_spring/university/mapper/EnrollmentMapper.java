package com.concepts.learning_spring.university.mapper;

import com.concepts.learning_spring.university.dto.EnrollmentRequestDTO;
import com.concepts.learning_spring.university.dto.EnrollmentResponseDTO;
import com.concepts.learning_spring.university.entity.Enrollment;
import com.concepts.learning_spring.university.model.EnrollmentModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EnrollmentMapper {

    // Entity <-> Model mappings
    @Mapping(target = "student.enrollments", ignore = true)
    @Mapping(target = "course.enrollments", ignore = true)
    EnrollmentModel entityToModel(Enrollment enrollment);
    
    @Mapping(target = "student.enrollments", ignore = true)
    @Mapping(target = "course.enrollments", ignore = true)
    Enrollment modelToEntity(EnrollmentModel enrollmentModel);
    
    List<EnrollmentModel> entitiesToModels(List<Enrollment> enrollments);
    
    List<Enrollment> modelsToEntities(List<EnrollmentModel> enrollmentModels);

    // DTO <-> Entity mappings
    @Mapping(target = "student", expression = "java(mapStudentBasic(enrollment.getStudent()))")
    @Mapping(target = "course", expression = "java(mapCourseBasic(enrollment.getCourse()))")
    EnrollmentResponseDTO entityToResponseDto(Enrollment enrollment);
    
    List<EnrollmentResponseDTO> entitiesToResponseDtos(List<Enrollment> enrollments);

    // Helper methods for basic DTOs
    default EnrollmentResponseDTO.StudentBasicDTO mapStudentBasic(com.concepts.learning_spring.university.entity.Student student) {
        if (student == null) return null;
        return EnrollmentResponseDTO.StudentBasicDTO.builder()
            .id(student.getId())
            .studentName(student.getStudentName())
            .studentEmail(student.getStudentEmail())
            .build();
    }
    
    default EnrollmentResponseDTO.CourseBasicDTO mapCourseBasic(com.concepts.learning_spring.university.entity.Course course) {
        if (course == null) return null;
        return EnrollmentResponseDTO.CourseBasicDTO.builder()
            .id(course.getId())
            .courseName(course.getCourseName())
            .build();
    }
}
