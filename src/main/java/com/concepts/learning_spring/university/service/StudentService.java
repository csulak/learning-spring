package com.concepts.learning_spring.university.service;

import com.concepts.learning_spring.university.model.StudentModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface StudentService {
    
    StudentModel createStudent(StudentModel studentModel, UUID updatedBy);
    
    StudentModel getStudentById(UUID id);
    
    StudentModel getStudentByEmail(String email);
    
    List<StudentModel> getAllStudents();
    
    Page<StudentModel> getAllStudents(Pageable pageable);
    
    StudentModel updateStudent(UUID id, StudentModel studentModel, UUID updatedBy);
    
    void deleteStudent(UUID id);
    
    void softDeleteStudent(UUID id, UUID updatedBy);
    
    boolean existsById(UUID id);
    
    boolean existsByEmail(String email);
    
    long countStudents();
    
    // Enrollment related methods
    StudentModel enrollStudentInCourse(UUID studentId, UUID courseId, UUID updatedBy);
    
    StudentModel unenrollStudentFromCourse(UUID studentId, UUID courseId, UUID updatedBy);
    
    List<StudentModel> getStudentsByCourse(UUID courseId);
}
