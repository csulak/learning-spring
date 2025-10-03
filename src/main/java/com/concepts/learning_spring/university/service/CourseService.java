package com.concepts.learning_spring.university.service;

import com.concepts.learning_spring.university.model.CourseModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface CourseService {
    
    CourseModel createCourse(CourseModel courseModel, UUID updatedBy);
    
    CourseModel getCourseById(UUID id);
    
    CourseModel getCourseByName(String courseName);
    
    List<CourseModel> getAllCourses();
    
    Page<CourseModel> getAllCourses(Pageable pageable);
    
    CourseModel updateCourse(UUID id, CourseModel courseModel, UUID updatedBy);
    
    void deleteCourse(UUID id);
    
    void softDeleteCourse(UUID id, UUID updatedBy);
    
    boolean existsById(UUID id);
    
    boolean existsByName(String courseName);
    
    long countCourses();
    
    // Enrollment related methods
    List<CourseModel> getCoursesByStudent(UUID studentId);
    
    long countStudentsInCourse(UUID courseId);
}
