package com.concepts.learning_spring.university.controller;

import com.concepts.learning_spring.university.dto.CourseRequestDTO;
import com.concepts.learning_spring.university.dto.CourseResponseDTO;
import com.concepts.learning_spring.university.dto.StudentRequestDTO;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Admin Controller", description = "Administrative operations for managing students and courses")
public class AdminController {

    private final StudentService studentService;
    private final CourseService courseService;
    private final StudentMapper studentMapper;
    private final CourseMapper courseMapper;

    // TODO: In the future, get this from authentication context
    private static final UUID ADMIN_USER_ID = UUID.randomUUID();

    // ==================== STUDENT MANAGEMENT ====================

    @Operation(summary = "Create a new student", description = "Creates a new student in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Student created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "409", description = "Student with email already exists")
    })
    @PostMapping("/students")
    public ResponseEntity<StudentResponseDTO> createStudent(
            @Valid @RequestBody StudentRequestDTO studentRequestDTO) {
        log.info("Admin creating new student with email: {}", studentRequestDTO.getStudentEmail());
        
        StudentModel studentModel = studentMapper.requestDtoToModel(studentRequestDTO);
        StudentModel createdStudent = studentService.createStudent(studentModel, ADMIN_USER_ID);
        StudentResponseDTO responseDTO = studentMapper.modelToResponseDto(createdStudent);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @Operation(summary = "Get all students", description = "Retrieves a paginated list of all students")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Students retrieved successfully")
    })
    @GetMapping("/students")
    public ResponseEntity<Page<StudentResponseDTO>> getAllStudents(
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Admin fetching all students with pagination");
        
        Page<StudentModel> studentPage = studentService.getAllStudents(pageable);
        Page<StudentResponseDTO> responsePage = studentPage.map(studentMapper::modelToResponseDto);
        
        return ResponseEntity.ok(responsePage);
    }

    @Operation(summary = "Get student by ID", description = "Retrieves a specific student by their ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Student found"),
        @ApiResponse(responseCode = "404", description = "Student not found")
    })
    @GetMapping("/students/{id}")
    public ResponseEntity<StudentResponseDTO> getStudentById(
            @Parameter(description = "Student ID") @PathVariable UUID id) {
        log.debug("Admin fetching student by ID: {}", id);
        
        StudentModel student = studentService.getStudentById(id);
        StudentResponseDTO responseDTO = studentMapper.modelToResponseDto(student);
        
        return ResponseEntity.ok(responseDTO);
    }

    @Operation(summary = "Update a student", description = "Updates an existing student's information")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Student updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Student not found"),
        @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    @PutMapping("/students/{id}")
    public ResponseEntity<StudentResponseDTO> updateStudent(
            @Parameter(description = "Student ID") @PathVariable UUID id,
            @Valid @RequestBody StudentRequestDTO studentRequestDTO) {
        log.info("Admin updating student with ID: {}", id);
        
        StudentModel studentModel = studentMapper.requestDtoToModel(studentRequestDTO);
        StudentModel updatedStudent = studentService.updateStudent(id, studentModel, ADMIN_USER_ID);
        StudentResponseDTO responseDTO = studentMapper.modelToResponseDto(updatedStudent);
        
        return ResponseEntity.ok(responseDTO);
    }

    @Operation(summary = "Delete a student", description = "Soft deletes a student from the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Student deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Student not found")
    })
    @DeleteMapping("/students/{id}")
    public ResponseEntity<Void> deleteStudent(
            @Parameter(description = "Student ID") @PathVariable UUID id) {
        log.info("Admin deleting student with ID: {}", id);
        
        studentService.softDeleteStudent(id, ADMIN_USER_ID);
        
        return ResponseEntity.noContent().build();
    }

    // ==================== COURSE MANAGEMENT ====================

    @Operation(summary = "Create a new course", description = "Creates a new course in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Course created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "409", description = "Course with name already exists")
    })
    @PostMapping("/courses")
    public ResponseEntity<CourseResponseDTO> createCourse(
            @Valid @RequestBody CourseRequestDTO courseRequestDTO) {
        log.info("Admin creating new course with name: {}", courseRequestDTO.getCourseName());
        
        CourseModel courseModel = courseMapper.requestDtoToModel(courseRequestDTO);
        CourseModel createdCourse = courseService.createCourse(courseModel, ADMIN_USER_ID);
        CourseResponseDTO responseDTO = courseMapper.modelToResponseDto(createdCourse);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @Operation(summary = "Get all courses", description = "Retrieves a paginated list of all courses")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Courses retrieved successfully")
    })
    @GetMapping("/courses")
    public ResponseEntity<Page<CourseResponseDTO>> getAllCourses(
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Admin fetching all courses with pagination");
        
        Page<CourseModel> coursePage = courseService.getAllCourses(pageable);
        Page<CourseResponseDTO> responsePage = coursePage.map(courseMapper::modelToResponseDto);
        
        return ResponseEntity.ok(responsePage);
    }

    @Operation(summary = "Get course by ID", description = "Retrieves a specific course by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Course found"),
        @ApiResponse(responseCode = "404", description = "Course not found")
    })
    @GetMapping("/courses/{id}")
    public ResponseEntity<CourseResponseDTO> getCourseById(
            @Parameter(description = "Course ID") @PathVariable UUID id) {
        log.debug("Admin fetching course by ID: {}", id);
        
        CourseModel course = courseService.getCourseById(id);
        CourseResponseDTO responseDTO = courseMapper.modelToResponseDto(course);
        
        return ResponseEntity.ok(responseDTO);
    }

    @Operation(summary = "Update a course", description = "Updates an existing course's information")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Course updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Course not found"),
        @ApiResponse(responseCode = "409", description = "Course name already exists")
    })
    @PutMapping("/courses/{id}")
    public ResponseEntity<CourseResponseDTO> updateCourse(
            @Parameter(description = "Course ID") @PathVariable UUID id,
            @Valid @RequestBody CourseRequestDTO courseRequestDTO) {
        log.info("Admin updating course with ID: {}", id);
        
        CourseModel courseModel = courseMapper.requestDtoToModel(courseRequestDTO);
        CourseModel updatedCourse = courseService.updateCourse(id, courseModel, ADMIN_USER_ID);
        CourseResponseDTO responseDTO = courseMapper.modelToResponseDto(updatedCourse);
        
        return ResponseEntity.ok(responseDTO);
    }

    @Operation(summary = "Delete a course", description = "Soft deletes a course from the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Course deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Course not found")
    })
    @DeleteMapping("/courses/{id}")
    public ResponseEntity<Void> deleteCourse(
            @Parameter(description = "Course ID") @PathVariable UUID id) {
        log.info("Admin deleting course with ID: {}", id);
        
        courseService.softDeleteCourse(id, ADMIN_USER_ID);
        
        return ResponseEntity.noContent().build();
    }
}
