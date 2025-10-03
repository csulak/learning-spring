package com.concepts.learning_spring.university.repository;

import com.concepts.learning_spring.university.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentRepository {
    
    Student save(Student student);
    
    Optional<Student> findById(UUID id);
    
    Optional<Student> findByStudentEmail(String email);
    
    List<Student> findAll();
    
    Page<Student> findAll(Pageable pageable);
    
    boolean existsById(UUID id);
    
    boolean existsByStudentEmail(String email);
    
    void deleteById(UUID id);
    
    void softDeleteById(UUID id);
    
    long count();
}
