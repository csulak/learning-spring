package com.concepts.learning_spring.university.mapper;

import com.concepts.learning_spring.university.dto.CourseRequestDTO;
import com.concepts.learning_spring.university.dto.CourseResponseDTO;
import com.concepts.learning_spring.university.entity.Course;
import com.concepts.learning_spring.university.model.CourseModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring", uses = {EnrollmentMapper.class})
public interface CourseMapper {

    // Entity <-> Model mappings
    CourseModel entityToModel(Course course);
    
    Course modelToEntity(CourseModel courseModel);
    
    List<CourseModel> entitiesToModels(List<Course> courses);
    
    List<Course> modelsToEntities(List<CourseModel> courseModels);

    // DTO <-> Model mappings
    CourseModel requestDtoToModel(CourseRequestDTO requestDTO);
    
    @Mapping(target = "enrollments", source = "enrollments")
    CourseResponseDTO modelToResponseDto(CourseModel courseModel);
    
    List<CourseResponseDTO> modelsToResponseDtos(List<CourseModel> courseModels);

    // DTO <-> Entity mappings (direct)
    Course requestDtoToEntity(CourseRequestDTO requestDTO);
    
    @Mapping(target = "enrollments", source = "enrollments")
    CourseResponseDTO entityToResponseDto(Course course);
    
    List<CourseResponseDTO> entitiesToResponseDtos(List<Course> courses);

    // Update entity from DTO
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "enrollments", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    void updateEntityFromRequestDto(CourseRequestDTO requestDTO, @MappingTarget Course course);
}
