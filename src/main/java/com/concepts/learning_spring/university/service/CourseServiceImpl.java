package com.concepts.learning_spring.university.service;

import com.concepts.learning_spring.university.entity.Course;
import com.concepts.learning_spring.university.entity.Enrollment;
import com.concepts.learning_spring.university.exception.CourseNotFoundException;
import com.concepts.learning_spring.university.exception.DuplicateResourceException;
import com.concepts.learning_spring.university.mapper.CourseMapper;
import com.concepts.learning_spring.university.model.CourseModel;
import com.concepts.learning_spring.university.repository.CourseRepository;
import com.concepts.learning_spring.university.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseMapper courseMapper;

    @Override
    @Transactional
    public CourseModel createCourse(CourseModel courseModel, UUID updatedBy) {
        log.info("Creating new course with name: {}", courseModel.getCourseName());
        
        if (courseRepository.existsByCourseName(courseModel.getCourseName())) {
            throw new DuplicateResourceException("Course", "name", courseModel.getCourseName());
        }
        
        Course course = courseMapper.modelToEntity(courseModel);
        course.setUpdatedBy(updatedBy);
        
        Course savedCourse = courseRepository.save(course);
        log.info("Course created successfully with ID: {}", savedCourse.getId());
        
        return courseMapper.entityToModel(savedCourse);
    }

    @Override
    public CourseModel getCourseById(UUID id) {
        log.debug("Fetching course by ID: {}", id);
        
        Course course = courseRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Course not found with ID: " + id));
        
        return courseMapper.entityToModel(course);
    }

    @Override
    public CourseModel getCourseByName(String courseName) {
        log.debug("Fetching course by name: {}", courseName);
        
        Course course = courseRepository.findByCourseName(courseName)
            .orElseThrow(() -> new CourseNotFoundException("name", courseName));
        
        return courseMapper.entityToModel(course);
    }

    @Override
    public List<CourseModel> getAllCourses() {
        log.debug("Fetching all courses");
        
        List<Course> courses = courseRepository.findAll();
        return courseMapper.entitiesToModels(courses);
    }

    @Override
    public Page<CourseModel> getAllCourses(Pageable pageable) {
        log.debug("Fetching courses with pagination: page {}, size {}", 
                  pageable.getPageNumber(), pageable.getPageSize());
        
        Page<Course> coursePage = courseRepository.findAll(pageable);
        return coursePage.map(courseMapper::entityToModel);
    }

    @Override
    @Transactional
    public CourseModel updateCourse(UUID id, CourseModel courseModel, UUID updatedBy) {
        log.info("Updating course with ID: {}", id);
        
        Course existingCourse = courseRepository.findById(id)
            .orElseThrow(() -> new CourseNotFoundException(id));
        
        // Check if name is being changed and if new name already exists
        if (!existingCourse.getCourseName().equals(courseModel.getCourseName()) &&
            courseRepository.existsByCourseName(courseModel.getCourseName())) {
            throw new DuplicateResourceException("Course", "name", courseModel.getCourseName());
        }
        
        existingCourse.setCourseName(courseModel.getCourseName());
        existingCourse.setUpdatedBy(updatedBy);
        
        Course updatedCourse = courseRepository.save(existingCourse);
        log.info("Course updated successfully with ID: {}", updatedCourse.getId());
        
        return courseMapper.entityToModel(updatedCourse);
    }

    @Override
    @Transactional
    public void deleteCourse(UUID id) {
        log.info("Hard deleting course with ID: {}", id);
        
        if (!courseRepository.existsById(id)) {
            throw new CourseNotFoundException(id);
        }
        
        courseRepository.deleteById(id);
        log.info("Course hard deleted successfully with ID: {}", id);
    }

    @Override
    @Transactional
    public void softDeleteCourse(UUID id, UUID updatedBy) {
        log.info("Soft deleting course with ID: {}", id);
        
        Course course = courseRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Course not found with ID: " + id));
        
        course.setDeletedAt(LocalDateTime.now());
        course.setUpdatedBy(updatedBy);
        courseRepository.save(course);
        
        log.info("Course soft deleted successfully with ID: {}", id);
    }

    @Override
    public boolean existsById(UUID id) {
        return courseRepository.existsById(id);
    }

    @Override
    public boolean existsByName(String courseName) {
        return courseRepository.existsByCourseName(courseName);
    }

    @Override
    public long countCourses() {
        return courseRepository.count();
    }

    @Override
    public List<CourseModel> getCoursesByStudent(UUID studentId) {
        log.debug("Fetching courses for student: {}", studentId);
        
        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(studentId);
        List<Course> courses = enrollments.stream()
            .map(Enrollment::getCourse)
            .toList();
        
        return courseMapper.entitiesToModels(courses);
    }

    @Override
    public long countStudentsInCourse(UUID courseId) {
        log.debug("Counting students in course: {}", courseId);
        return enrollmentRepository.countByCourseId(courseId);
    }
}
