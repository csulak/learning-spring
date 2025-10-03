package com.concepts.learning_spring.university.repository;

import com.concepts.learning_spring.university.entity.Enrollment;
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
public class EnrollmentRepositoryImpl implements EnrollmentRepository {

    private final EntityManager entityManager;

    @Override
    public Enrollment save(Enrollment enrollment) {
        if (enrollment.getId() == null) {
            entityManager.persist(enrollment);
            return enrollment;
        } else {
            return entityManager.merge(enrollment);
        }
    }

    @Override
    public Optional<Enrollment> findById(UUID id) {
        try {
            Enrollment enrollment = entityManager.find(Enrollment.class, id);
            return Optional.ofNullable(enrollment);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<Enrollment> findByStudentIdAndCourseId(UUID studentId, UUID courseId) {
        try {
            TypedQuery<Enrollment> query = entityManager.createQuery(
                "SELECT e FROM Enrollment e WHERE e.student.id = :studentId AND e.course.id = :courseId", 
                Enrollment.class);
            query.setParameter("studentId", studentId);
            query.setParameter("courseId", courseId);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Enrollment> findByStudentId(UUID studentId) {
        TypedQuery<Enrollment> query = entityManager.createQuery(
            "SELECT e FROM Enrollment e WHERE e.student.id = :studentId ORDER BY e.enrollmentDate DESC", 
            Enrollment.class);
        query.setParameter("studentId", studentId);
        return query.getResultList();
    }

    @Override
    public List<Enrollment> findByCourseId(UUID courseId) {
        TypedQuery<Enrollment> query = entityManager.createQuery(
            "SELECT e FROM Enrollment e WHERE e.course.id = :courseId ORDER BY e.enrollmentDate DESC", 
            Enrollment.class);
        query.setParameter("courseId", courseId);
        return query.getResultList();
    }

    @Override
    public List<Enrollment> findAll() {
        TypedQuery<Enrollment> query = entityManager.createQuery(
            "SELECT e FROM Enrollment e ORDER BY e.enrollmentDate DESC", Enrollment.class);
        return query.getResultList();
    }

    @Override
    public Page<Enrollment> findAll(Pageable pageable) {
        TypedQuery<Enrollment> query = entityManager.createQuery(
            "SELECT e FROM Enrollment e ORDER BY e.enrollmentDate DESC", Enrollment.class);
        
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());
        
        List<Enrollment> enrollments = query.getResultList();
        
        TypedQuery<Long> countQuery = entityManager.createQuery(
            "SELECT COUNT(e) FROM Enrollment e", Long.class);
        long total = countQuery.getSingleResult();
        
        return new PageImpl<>(enrollments, pageable, total);
    }

    @Override
    public boolean existsById(UUID id) {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(e) FROM Enrollment e WHERE e.id = :id", Long.class);
        query.setParameter("id", id);
        return query.getSingleResult() > 0;
    }

    @Override
    public boolean existsByStudentIdAndCourseId(UUID studentId, UUID courseId) {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(e) FROM Enrollment e WHERE e.student.id = :studentId AND e.course.id = :courseId", 
            Long.class);
        query.setParameter("studentId", studentId);
        query.setParameter("courseId", courseId);
        return query.getSingleResult() > 0;
    }

    @Override
    public void deleteById(UUID id) {
        Enrollment enrollment = entityManager.find(Enrollment.class, id);
        if (enrollment != null) {
            entityManager.remove(enrollment);
        }
    }

    @Override
    public void softDeleteById(UUID id) {
        Enrollment enrollment = entityManager.find(Enrollment.class, id);
        if (enrollment != null) {
            enrollment.setDeletedAt(LocalDateTime.now());
            entityManager.merge(enrollment);
        }
    }

    @Override
    public void deleteByStudentIdAndCourseId(UUID studentId, UUID courseId) {
        Optional<Enrollment> enrollment = findByStudentIdAndCourseId(studentId, courseId);
        enrollment.ifPresent(entityManager::remove);
    }

    @Override
    public long count() {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(e) FROM Enrollment e", Long.class);
        return query.getSingleResult();
    }

    @Override
    public long countByStudentId(UUID studentId) {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(e) FROM Enrollment e WHERE e.student.id = :studentId", Long.class);
        query.setParameter("studentId", studentId);
        return query.getSingleResult();
    }

    @Override
    public long countByCourseId(UUID courseId) {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(e) FROM Enrollment e WHERE e.course.id = :courseId", Long.class);
        query.setParameter("courseId", courseId);
        return query.getSingleResult();
    }
}
