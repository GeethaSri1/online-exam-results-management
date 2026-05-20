/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 * This code is proprietary and confidential.
 * Unauthorized copying or distribution of this file is strictly prohibited.
 */

package com.example.demo.controllers;

import com.example.demo.dtos.QuestionReviewDTO;
import com.example.demo.dtos.ResultDTO;
import com.example.demo.models.Exam;
import com.example.demo.models.ExamAttempt;
import com.example.demo.models.Student;
import com.example.demo.services.ExamAttemptService;
import com.example.demo.services.ExamService;
import com.example.demo.services.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller responsible for managing student exam attempts.
 *
 * <p>This controller exposes APIs to:
 * <ul>
 *   <li>Start an exam for a student</li>
 *   <li>Submit an exam attempt</li>
 *   <li>Fetch exam results</li>
 *   <li>Review answers question-wise</li>
 * </ul>
 *
 * <p>Base URL: <b>/examAttempt</b>
 *
 * <p>All endpoints are CORS enabled.
 *
 * @author Chakram
 */
@RestController
@RequestMapping("/examAttempt")
@RequiredArgsConstructor
@CrossOrigin("*")
@Slf4j
public class ExamAttemptController {

    /**
     * Service handling business logic related to exam attempts.
     */
    private final ExamAttemptService examAttemptService;

    /**
     * Service for retrieving exam details.
     */
    private final ExamService examService;

    /**
     * Service for retrieving student details.
     */
    private final StudentService studentService;

    /**
     * Starts an exam attempt for a given student and exam.
     */
    @PostMapping("/{rollNumber}/exams/{examId}/start")
    public ResponseEntity<ExamAttempt> startExam(
            @PathVariable String rollNumber,
            @PathVariable String examId) {

        Student student = studentService.getStudentByRollNumber(rollNumber);
        Exam exam = examService.getExamById(examId);

        ExamAttempt attempt =
                examAttemptService.startExam(student, exam);

        return ResponseEntity.status(HttpStatus.CREATED).body(attempt);
    }

    /**
     * Submits an ongoing exam attempt.
     */
    @PostMapping("/submit")
    public ResponseEntity<ExamAttempt> submitExam(@RequestParam String attemptId, @RequestBody List<String> answers) {
        log.info("Submit exam request received | attemptId={} | answersCount={}",
                attemptId,
                answers.size()
        );
        ExamAttempt evaluatedAttempt = examAttemptService.submitExam(attemptId, answers);
        log.info("Exam submitted successfully | attemptId={} | score={}",
                attemptId,
                evaluatedAttempt.getScore()
        );
        return ResponseEntity.ok(evaluatedAttempt);
    }

    /**
     * Retrieves the final result of an exam attempt.
     */
    @GetMapping("/{attemptId}/result")
    public ResponseEntity<ResultDTO> getResult(@PathVariable String attemptId) {
        log.info("Result fetch request received | attemptId={}", attemptId);
        ResultDTO result = examAttemptService.getResult(attemptId);
        log.info("Result fetched successfully | attemptId={} | score={}",
                attemptId,
                result.getScore()
        );
        return ResponseEntity.ok(result);
    }

    /**
     * Provides a detailed question-wise review of an exam attempt.
     */
    @GetMapping("/{attemptId}/review")
    public ResponseEntity<List<QuestionReviewDTO>> review(@PathVariable String attemptId) {
        log.info("Review request received | attemptId={}", attemptId);
        List<QuestionReviewDTO> reviewList = examAttemptService.getReview(attemptId);
        log.info("Review generated successfully | attemptId={} | questionsReviewed={}",
                attemptId,
                reviewList.size()
        );
        return ResponseEntity.ok(reviewList);
    }
}
