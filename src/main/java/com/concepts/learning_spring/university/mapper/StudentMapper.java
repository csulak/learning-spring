package com.concepts.learning_spring.university.mapper;

import com.concepts.learning_spring.university.dto.StudentRequestDTO;
import com.concepts.learning_spring.university.dto.StudentResponseDTO;
import com.concepts.learning_spring.university.entity.Student;
import com.concepts.learning_spring.university.model.StudentModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring", uses = {EnrollmentMapper.class})
public interface StudentMapper {

    // Entity <-> Model mappings
    StudentModel entityToModel(Student student);
    
    Student modelToEntity(StudentModel studentModel);
    
    List<StudentModel> entitiesToModels(List<Student> students);
    
    List<Student> modelsToEntities(List<StudentModel> studentModels);

    // DTO <-> Model mappings
    StudentModel requestDtoToModel(StudentRequestDTO requestDTO);
    
    @Mapping(target = "enrollments", source = "enrollments")
    StudentResponseDTO modelToResponseDto(StudentModel studentModel);
    
    List<StudentResponseDTO> modelsToResponseDtos(List<StudentModel> studentModels);

    // DTO <-> Entity mappings (direct)
    Student requestDtoToEntity(StudentRequestDTO requestDTO);
    
    @Mapping(target = "enrollments", source = "enrollments")
    StudentResponseDTO entityToResponseDto(Student student);
    
    List<StudentResponseDTO> entitiesToResponseDtos(List<Student> students);

    // Update entity from DTO
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "enrollments", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    void updateEntityFromRequestDto(StudentRequestDTO requestDTO, @MappingTarget Student student);
}
