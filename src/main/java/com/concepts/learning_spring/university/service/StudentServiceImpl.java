package com.concepts.learning_spring.university.service;

import com.concepts.learning_spring.university.entity.Course;
import com.concepts.learning_spring.university.entity.Enrollment;
import com.concepts.learning_spring.university.entity.Student;
import com.concepts.learning_spring.university.exception.CourseNotFoundException;
import com.concepts.learning_spring.university.exception.DuplicateResourceException;
import com.concepts.learning_spring.university.exception.EnrollmentNotFoundException;
import com.concepts.learning_spring.university.exception.StudentNotFoundException;
import com.concepts.learning_spring.university.mapper.StudentMapper;
import com.concepts.learning_spring.university.model.StudentModel;
import com.concepts.learning_spring.university.repository.CourseRepository;
import com.concepts.learning_spring.university.repository.EnrollmentRepository;
import com.concepts.learning_spring.university.repository.StudentRepository;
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
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentMapper studentMapper;

    @Override
    @Transactional
    public StudentModel createStudent(StudentModel studentModel, UUID updatedBy) {
        log.info("Creating new student with email: {}", studentModel.getStudentEmail());
        
        if (studentRepository.existsByStudentEmail(studentModel.getStudentEmail())) {
            throw new DuplicateResourceException("Student", "email", studentModel.getStudentEmail());
        }
        
        Student student = studentMapper.modelToEntity(studentModel);
        student.setUpdatedBy(updatedBy);
        
        Student savedStudent = studentRepository.save(student);
        log.info("Student created successfully with ID: {}", savedStudent.getId());
        
        return studentMapper.entityToModel(savedStudent);
    }

    @Override
    public StudentModel getStudentById(UUID id) {
        log.debug("Fetching student by ID: {}", id);
        
        Student student = studentRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + id));
        
        return studentMapper.entityToModel(student);
    }

    @Override
    public StudentModel getStudentByEmail(String email) {
        log.debug("Fetching student by email: {}", email);
        
        Student student = studentRepository.findByStudentEmail(email)
            .orElseThrow(() -> new StudentNotFoundException("email", email));
        
        return studentMapper.entityToModel(student);
    }

    @Override
    public List<StudentModel> getAllStudents() {
        log.debug("Fetching all students");
        
        List<Student> students = studentRepository.findAll();
        return studentMapper.entitiesToModels(students);
    }

    @Override
    public Page<StudentModel> getAllStudents(Pageable pageable) {
        log.debug("Fetching students with pagination: page {}, size {}", 
                  pageable.getPageNumber(), pageable.getPageSize());
        
        Page<Student> studentPage = studentRepository.findAll(pageable);
        return studentPage.map(studentMapper::entityToModel);
    }

    @Override
    @Transactional
    public StudentModel updateStudent(UUID id, StudentModel studentModel, UUID updatedBy) {
        log.info("Updating student with ID: {}", id);
        
        Student existingStudent = studentRepository.findById(id)
            .orElseThrow(() -> new StudentNotFoundException(id));
        
        // Check if email is being changed and if new email already exists
        if (!existingStudent.getStudentEmail().equals(studentModel.getStudentEmail()) &&
            studentRepository.existsByStudentEmail(studentModel.getStudentEmail())) {
            throw new DuplicateResourceException("Student", "email", studentModel.getStudentEmail());
        }
        
        existingStudent.setStudentName(studentModel.getStudentName());
        existingStudent.setStudentEmail(studentModel.getStudentEmail());
        existingStudent.setUpdatedBy(updatedBy);
        
        Student updatedStudent = studentRepository.save(existingStudent);
        log.info("Student updated successfully with ID: {}", updatedStudent.getId());
        
        return studentMapper.entityToModel(updatedStudent);
    }

    @Override
    @Transactional
    public void deleteStudent(UUID id) {
        log.info("Hard deleting student with ID: {}", id);
        
        if (!studentRepository.existsById(id)) {
            throw new StudentNotFoundException(id);
        }
        
        studentRepository.deleteById(id);
        log.info("Student hard deleted successfully with ID: {}", id);
    }

    @Override
    @Transactional
    public void softDeleteStudent(UUID id, UUID updatedBy) {
        log.info("Soft deleting student with ID: {}", id);
        
        Student student = studentRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + id));
        
        student.setDeletedAt(LocalDateTime.now());
        student.setUpdatedBy(updatedBy);
        studentRepository.save(student);
        
        log.info("Student soft deleted successfully with ID: {}", id);
    }

    @Override
    public boolean existsById(UUID id) {
        return studentRepository.existsById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return studentRepository.existsByStudentEmail(email);
    }

    @Override
    public long countStudents() {
        return studentRepository.count();
    }

    @Override
    @Transactional
    public StudentModel enrollStudentInCourse(UUID studentId, UUID courseId, UUID updatedBy) {
        log.info("Enrolling student {} in course {}", studentId, courseId);
        
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new StudentNotFoundException(studentId));
        
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new CourseNotFoundException(courseId));
        
        if (enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new DuplicateResourceException("Enrollment", "student-course combination", studentId + "-" + courseId);
        }
        
        Enrollment enrollment = Enrollment.builder()
            .student(student)
            .course(course)
            .enrollmentDate(LocalDateTime.now())
            .status(Enrollment.EnrollmentStatus.ACTIVE)
            .build();
        enrollment.setUpdatedBy(updatedBy);
        
        enrollmentRepository.save(enrollment);
        log.info("Student {} successfully enrolled in course {}", studentId, courseId);
        
        return studentMapper.entityToModel(student);
    }

    @Override
    @Transactional
    public StudentModel unenrollStudentFromCourse(UUID studentId, UUID courseId, UUID updatedBy) {
        log.info("Unenrolling student {} from course {}", studentId, courseId);
        
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new StudentNotFoundException(studentId));
        
        Enrollment enrollment = enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId)
            .orElseThrow(() -> new EnrollmentNotFoundException(studentId, courseId));
        
        enrollment.setDeletedAt(LocalDateTime.now());
        enrollment.setUpdatedBy(updatedBy);
        enrollmentRepository.save(enrollment);
        
        log.info("Student {} successfully unenrolled from course {}", studentId, courseId);
        
        return studentMapper.entityToModel(student);
    }

    @Override
    public List<StudentModel> getStudentsByCourse(UUID courseId) {
        log.debug("Fetching students enrolled in course: {}", courseId);
        
        List<Enrollment> enrollments = enrollmentRepository.findByCourseId(courseId);
        List<Student> students = enrollments.stream()
            .map(Enrollment::getStudent)
            .toList();
        
        return studentMapper.entitiesToModels(students);
    }
}
