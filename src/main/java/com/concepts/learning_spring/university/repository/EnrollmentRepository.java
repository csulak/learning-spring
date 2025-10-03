package com.concepts.learning_spring.university.repository;

import com.concepts.learning_spring.university.entity.Enrollment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnrollmentRepository {
    
    Enrollment save(Enrollment enrollment);
    
    Optional<Enrollment> findById(UUID id);
    
    Optional<Enrollment> findByStudentIdAndCourseId(UUID studentId, UUID courseId);
    
    List<Enrollment> findByStudentId(UUID studentId);
    
    List<Enrollment> findByCourseId(UUID courseId);
    
    List<Enrollment> findAll();
    
    Page<Enrollment> findAll(Pageable pageable);
    
    boolean existsById(UUID id);
    
    boolean existsByStudentIdAndCourseId(UUID studentId, UUID courseId);
    
    void deleteById(UUID id);
    
    void softDeleteById(UUID id);
    
    void deleteByStudentIdAndCourseId(UUID studentId, UUID courseId);
    
    long count();
    
    long countByStudentId(UUID studentId);
    
    long countByCourseId(UUID courseId);
}
