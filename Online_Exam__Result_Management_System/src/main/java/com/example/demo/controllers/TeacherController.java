package com.example.demo.controllers;

import com.example.demo.dtos.LoginRequestDTO;
import com.example.demo.dtos.LoginResponseDTO;
import com.example.demo.dtos.ExamResultsSummaryDTO;
import com.example.demo.dtos.QuestionRequestDTO;
import com.example.demo.models.Exam;
import com.example.demo.models.Questions;
import com.example.demo.models.Teacher;
import com.example.demo.security.JwtUtil;
import com.example.demo.services.TeacherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller responsible for teacher-related operations.
 *
 * <p>This controller allows:
 * <ul>
 *     <li>Teacher registration</li>
 *     <li>Teacher login</li>
 *     <li>Adding questions to an exam</li>
 * </ul>
 *
 * <p>Base URL: <b>/teachers</b>
 *
 * <p>All APIs are CORS enabled.
 *
 * @author Chakram
 */
@RestController
@RequestMapping("/teachers")
@RequiredArgsConstructor
@CrossOrigin("*")
@Slf4j
public class TeacherController {

    /**
     * Service layer handling teacher business logic.
     */
    private final TeacherService teacherService;
    
    /**
     * JWT utility for token generation
     */
    private final JwtUtil jwtUtil;

    /**
     * Creates a new teacher.
     *
     * <p>This API validates the teacher object and persists it in the database.
     *
     * @param teacher validated teacher entity
     * @return created {@link Teacher}
     */
    @PostMapping()
    public Teacher createTeacher(@Valid @RequestBody Teacher teacher) {
        log.info("Request received to create teacher with ID: {}", teacher.getTeacherId());
        Teacher createdTeacher = teacherService.createTeacher(teacher);
        log.info("Teacher created successfully with ID: {}", createdTeacher.getTeacherId());
        return createdTeacher;
    }

    /**
     * Authenticates a teacher using credentials and returns JWT token.
     *
     * <p>This API verifies:
     * <ul>
     *     <li>Teacher ID</li>
     *     <li>Password</li>
     * </ul>
     *
     * @param request login credentials (teacherId, password)
     * @return JWT token wrapped in LoginResponseDTO
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        log.info("Login attempt for teacherId: {}", request.getUserId());
        
        // Authenticate teacher
        Teacher teacher = teacherService.login(request.getUserId(), request.getPassword());
        
        // Generate JWT token
        String token = jwtUtil.generateToken(teacher.getTeacherId(), teacher.getName(), "TEACHER");
        
        // Build response
        LoginResponseDTO response = new LoginResponseDTO(
                token,
                teacher.getTeacherId(),
                teacher.getTeacherId(),  // email field
                "TEACHER",
                teacher.getName()
        );
        
        log.info("Login successful for teacherId: {}", teacher.getTeacherId());
        return ResponseEntity.ok(response);
    }

    /**
     * Get teacher information by teacher ID
     *
     * @param teacherId unique teacher identifier
     * @return Teacher information
     */
    @GetMapping("/{teacherId}")
    public ResponseEntity<Teacher> getTeacher(@PathVariable String teacherId) {
        log.info("Request received to fetch teacher with ID: {}", teacherId);
        Teacher teacher = teacherService.getTeacherById(teacherId);
        log.info("Teacher fetched successfully with ID: {}", teacherId);
        return ResponseEntity.ok(teacher);
    }

    /**
     * Adds questions to a specific exam created by a teacher.
     *
     * <p>This API:
     * <ul>
     *     <li>Validates teacher ownership</li>
     *     <li>Associates questions with an exam</li>
     *     <li>Saves questions in bulk</li>
     * </ul>
     *
     * @param teacherId unique teacher identifier
     * @param examId unique exam identifier
     * @param questions list of question request DTOs
     * @return list of persisted {@link Questions}
     */
    @PostMapping("/{teacherId}/exams/{examId}/questions")
    public ResponseEntity<List<Questions>> addQuestions(
            @PathVariable String teacherId,
            @PathVariable String examId,
            @RequestBody List<QuestionRequestDTO> questions) {

        log.info(
                "Request to add {} questions for examId: {} by teacherId: {}",
                questions.size(),
                examId,
                teacherId
        );

        List<Questions> savedQuestions =
                teacherService.addQuestions(teacherId, examId, questions);

        log.info(
                "Successfully added {} questions for examId: {}",
                savedQuestions.size(),
                examId
        );

        return ResponseEntity.ok(savedQuestions);
    }

    /**
     * Get exam results for a specific exam.
     *
     * <p>This API returns:
     * <ul>
     *     <li>List of all students who attempted the exam</li>
     *     <li>Their scores and accuracy percentages</li>
     *     <li>Sorted by accuracy (highest first)</li>
     * </ul>
     *
     * @param examId unique exam identifier
     * @return list of ExamResultsSummaryDTO sorted by accuracy descending
     */
    @GetMapping("/exams/{examId}/results")
    public ResponseEntity<List<ExamResultsSummaryDTO>> getExamResults(@PathVariable String examId) {
        log.info("Request to fetch results for exam: {}", examId);
        
        List<ExamResultsSummaryDTO> results = teacherService.getExamResults(examId);
        
        log.info("Fetched {} results for exam: {}", results.size(), examId);
        return ResponseEntity.ok(results);
    }

}
