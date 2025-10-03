package com.concepts.learning_spring.university.repository;

import com.concepts.learning_spring.university.entity.Student;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class StudentRepositoryImpl implements StudentRepository {

    private final EntityManager entityManager;

    @Override
    public Student save(Student student) {
        if (student.getId() == null) {
            entityManager.persist(student);
            return student;
        } else {
            return entityManager.merge(student);
        }
    }

    @Override
    public Optional<Student> findById(UUID id) {
        try {
            Student student = entityManager.find(Student.class, id);
            return Optional.ofNullable(student);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<Student> findByStudentEmail(String email) {
        try {
            TypedQuery<Student> query = entityManager.createQuery(
                "SELECT s FROM Student s WHERE s.studentEmail = :email", Student.class);
            query.setParameter("email", email);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Student> findAll() {
        TypedQuery<Student> query = entityManager.createQuery(
            "SELECT s FROM Student s ORDER BY s.createdAt DESC", Student.class);
        return query.getResultList();
    }

    @Override
    public Page<Student> findAll(Pageable pageable) {
        TypedQuery<Student> query = entityManager.createQuery(
            "SELECT s FROM Student s ORDER BY s.createdAt DESC", Student.class);
        
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());
        
        List<Student> students = query.getResultList();
        
        TypedQuery<Long> countQuery = entityManager.createQuery(
            "SELECT COUNT(s) FROM Student s", Long.class);
        long total = countQuery.getSingleResult();
        
        return new PageImpl<>(students, pageable, total);
    }

    @Override
    public boolean existsById(UUID id) {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(s) FROM Student s WHERE s.id = :id", Long.class);
        query.setParameter("id", id);
        return query.getSingleResult() > 0;
    }

    @Override
    public boolean existsByStudentEmail(String email) {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(s) FROM Student s WHERE s.studentEmail = :email", Long.class);
        query.setParameter("email", email);
        return query.getSingleResult() > 0;
    }

    @Override
    public void deleteById(UUID id) {
        Student student = entityManager.find(Student.class, id);
        if (student != null) {
            entityManager.remove(student);
        }
    }

    @Override
    public void softDeleteById(UUID id) {
        Student student = entityManager.find(Student.class, id);
        if (student != null) {
            student.setDeletedAt(LocalDateTime.now());
            entityManager.merge(student);
        }
    }

    @Override
    public long count() {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(s) FROM Student s", Long.class);
        return query.getSingleResult();
    }
}
