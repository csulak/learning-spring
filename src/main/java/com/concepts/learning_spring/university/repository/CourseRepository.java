package com.concepts.learning_spring.university.repository;

import com.concepts.learning_spring.university.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CourseRepository {
    
    Course save(Course course);
    
    Optional<Course> findById(UUID id);
    
    Optional<Course> findByCourseName(String courseName);
    
    List<Course> findAll();
    
    Page<Course> findAll(Pageable pageable);
    
    boolean existsById(UUID id);
    
    boolean existsByCourseName(String courseName);
    
    void deleteById(UUID id);
    
    void softDeleteById(UUID id);
    
    long count();
}
