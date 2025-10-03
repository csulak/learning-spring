package com.concepts.learning_spring.university.repository;

import com.concepts.learning_spring.university.entity.Course;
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
public class CourseRepositoryImpl implements CourseRepository {

    private final EntityManager entityManager;

    @Override
    public Course save(Course course) {
        if (course.getId() == null) {
            entityManager.persist(course);
            return course;
        } else {
            return entityManager.merge(course);
        }
    }

    @Override
    public Optional<Course> findById(UUID id) {
        try {
            Course course = entityManager.find(Course.class, id);
            return Optional.ofNullable(course);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<Course> findByCourseName(String courseName) {
        try {
            TypedQuery<Course> query = entityManager.createQuery(
                "SELECT c FROM Course c WHERE c.courseName = :courseName", Course.class);
            query.setParameter("courseName", courseName);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Course> findAll() {
        TypedQuery<Course> query = entityManager.createQuery(
            "SELECT c FROM Course c ORDER BY c.createdAt DESC", Course.class);
        return query.getResultList();
    }

    @Override
    public Page<Course> findAll(Pageable pageable) {
        TypedQuery<Course> query = entityManager.createQuery(
            "SELECT c FROM Course c ORDER BY c.createdAt DESC", Course.class);
        
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());
        
        List<Course> courses = query.getResultList();
        
        TypedQuery<Long> countQuery = entityManager.createQuery(
            "SELECT COUNT(c) FROM Course c", Long.class);
        long total = countQuery.getSingleResult();
        
        return new PageImpl<>(courses, pageable, total);
    }

    @Override
    public boolean existsById(UUID id) {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(c) FROM Course c WHERE c.id = :id", Long.class);
        query.setParameter("id", id);
        return query.getSingleResult() > 0;
    }

    @Override
    public boolean existsByCourseName(String courseName) {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(c) FROM Course c WHERE c.courseName = :courseName", Long.class);
        query.setParameter("courseName", courseName);
        return query.getSingleResult() > 0;
    }

    @Override
    public void deleteById(UUID id) {
        Course course = entityManager.find(Course.class, id);
        if (course != null) {
            entityManager.remove(course);
        }
    }

    @Override
    public void softDeleteById(UUID id) {
        Course course = entityManager.find(Course.class, id);
        if (course != null) {
            course.setDeletedAt(LocalDateTime.now());
            entityManager.merge(course);
        }
    }

    @Override
    public long count() {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(c) FROM Course c", Long.class);
        return query.getSingleResult();
    }
}
