package com.concepts.learning_spring.university.controller;

import com.concepts.learning_spring.university.dto.CourseResponseDTO;
import com.concepts.learning_spring.university.dto.EnrollmentRequestDTO;
import com.concepts.learning_spring.university.dto.StudentResponseDTO;
import com.concepts.learning_spring.university.mapper.CourseMapper;
import com.concepts.learning_spring.university.mapper.StudentMapper;
import com.concepts.learning_spring.university.model.CourseModel;
import com.concepts.learning_spring.university.model.StudentModel;
import com.concepts.learning_spring.university.service.CourseService;
import com.concepts.learning_spring.university.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Student Controller", description = "Student operations for managing course enrollments")
public class StudentController {

    private final StudentService studentService;
    private final CourseService courseService;
    private final StudentMapper studentMapper;
    private final CourseMapper courseMapper;

    // TODO: In the future, get this from authentication context
    private static final UUID CURRENT_USER_ID = UUID.randomUUID();

    // ==================== STUDENT PROFILE ====================

    @Operation(summary = "Get student profile", description = "Retrieves the student's profile information")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Student profile retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Student not found")
    })
    @GetMapping("/{studentId}/profile")
    public ResponseEntity<StudentResponseDTO> getStudentProfile(
            @Parameter(description = "Student ID") @PathVariable UUID studentId) {
        log.debug("Fetching profile for student: {}", studentId);
        
        StudentModel student = studentService.getStudentById(studentId);
        StudentResponseDTO responseDTO = studentMapper.modelToResponseDto(student);
        
        return ResponseEntity.ok(responseDTO);
    }

    // ==================== COURSE ENROLLMENT MANAGEMENT ====================

    @Operation(summary = "Get student's enrolled courses", description = "Retrieves all courses the student is enrolled in")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Courses retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Student not found")
    })
    @GetMapping("/{studentId}/courses")
    public ResponseEntity<List<CourseResponseDTO>> getStudentCourses(
            @Parameter(description = "Student ID") @PathVariable UUID studentId) {
        log.debug("Fetching courses for student: {}", studentId);
        
        // Verify student exists
        studentService.getStudentById(studentId);
        
        List<CourseModel> courses = courseService.getCoursesByStudent(studentId);
        List<CourseResponseDTO> responseDTOs = courseMapper.modelsToResponseDtos(courses);
        
        return ResponseEntity.ok(responseDTOs);
    }

    @Operation(summary = "Enroll student in a course", description = "Enrolls the student in a specific course")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Student enrolled successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data or student already enrolled"),
        @ApiResponse(responseCode = "404", description = "Student or course not found")
    })
    @PostMapping("/{studentId}/courses")
    public ResponseEntity<StudentResponseDTO> enrollInCourse(
            @Parameter(description = "Student ID") @PathVariable UUID studentId,
            @Valid @RequestBody EnrollmentRequestDTO enrollmentRequestDTO) {
        log.info("Enrolling student {} in course {}", studentId, enrollmentRequestDTO.getCourseId());
        
        StudentModel updatedStudent = studentService.enrollStudentInCourse(
            studentId, 
            enrollmentRequestDTO.getCourseId(), 
            CURRENT_USER_ID
        );
        
        StudentResponseDTO responseDTO = studentMapper.modelToResponseDto(updatedStudent);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @Operation(summary = "Unenroll student from a course", description = "Removes the student's enrollment from a specific course")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Student unenrolled successfully"),
        @ApiResponse(responseCode = "404", description = "Student, course, or enrollment not found")
    })
    @DeleteMapping("/{studentId}/courses/{courseId}")
    public ResponseEntity<StudentResponseDTO> unenrollFromCourse(
            @Parameter(description = "Student ID") @PathVariable UUID studentId,
            @Parameter(description = "Course ID") @PathVariable UUID courseId) {
        log.info("Unenrolling student {} from course {}", studentId, courseId);
        
        StudentModel updatedStudent = studentService.unenrollStudentFromCourse(
            studentId, 
            courseId, 
            CURRENT_USER_ID
        );
        
        StudentResponseDTO responseDTO = studentMapper.modelToResponseDto(updatedStudent);
        
        return ResponseEntity.ok(responseDTO);
    }

    // ==================== COURSE BROWSING ====================

    @Operation(summary = "Get available courses", description = "Retrieves all available courses that students can enroll in")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Available courses retrieved successfully")
    })
    @GetMapping("/courses/available")
    public ResponseEntity<List<CourseResponseDTO>> getAvailableCourses() {
        log.debug("Fetching all available courses");
        
        List<CourseModel> courses = courseService.getAllCourses();
        List<CourseResponseDTO> responseDTOs = courseMapper.modelsToResponseDtos(courses);
        
        return ResponseEntity.ok(responseDTOs);
    }

    @Operation(summary = "Get course details", description = "Retrieves detailed information about a specific course")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Course details retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Course not found")
    })
    @GetMapping("/courses/{courseId}")
    public ResponseEntity<CourseResponseDTO> getCourseDetails(
            @Parameter(description = "Course ID") @PathVariable UUID courseId) {
        log.debug("Fetching details for course: {}", courseId);
        
        CourseModel course = courseService.getCourseById(courseId);
        CourseResponseDTO responseDTO = courseMapper.modelToResponseDto(course);
        
        return ResponseEntity.ok(responseDTO);
    }
}
