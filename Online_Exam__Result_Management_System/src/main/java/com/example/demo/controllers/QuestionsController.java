/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 *  This code is proprietary and confidential.
 * Unauthorized copying or distribution is strictly prohibited.
 */

package com.example.demo.controllers;

import com.example.demo.dtos.QuestionRequestDTO;
import com.example.demo.models.Questions;
import com.example.demo.services.QuestionsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller that handles REST APIs related to Questions entity.
 * Supports:
 * ✔ Adding new questions
 * ✔ Fetching all questions
 * Base URL: /questions
 * Author: Chakram
 */
@RestController
@RequestMapping("/questions")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
public class QuestionsController {

    /**
     * Service for Questions details.
     */
    private final QuestionsService questionsService;

    /**
     * API to add new questions into the system.
     */
    @PostMapping("/exam/{examId}")
    public ResponseEntity<List<Questions>> addQuestions(
            @RequestParam String teacherId,
            @PathVariable String examId,
            @Valid @RequestBody List<QuestionRequestDTO> dtoList) {
        log.info("Add questions request received | teacherId={} | examId={} | questionsCount={}",
                teacherId,
                examId,
                dtoList.size());
        List<Questions> savedQuestions = questionsService.addQuestions(teacherId, examId, dtoList);
        log.info("Questions added successfully | examId={} | savedCount={}",
                examId,
                savedQuestions.size());
        return ResponseEntity.ok(savedQuestions);
    }

    /**
     * API to fetch all available questions.
     */
    @GetMapping
    public ResponseEntity<List<Questions>> getAllQuestions() {
        log.info("Fetch all questions request received");
        List<Questions> questionsList = questionsService.getAllQuestions();
        log.info("Fetched {} questions successfully", questionsList.size());
        return new ResponseEntity<>(questionsList, HttpStatus.OK);
    }

    /**
     * Get questions with pagination
     */
    @GetMapping("/paged")
    public ResponseEntity<Page<Questions>> getAllQuestionsWithPagination(
            @RequestParam int page,
            @RequestParam int size,
            @RequestParam(defaultValue = "questionText") String sortBy) {
        log.info("Fetch paged questions request | page={} | size={} | sortBy={}",
                page,
                size,
                sortBy);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        Page<Questions> questionsPage = questionsService.getAllQuestions(pageable);
        log.info("Paged questions fetched | totalElements={} | totalPages={}",
                questionsPage.getTotalElements(),
                questionsPage.getTotalPages()
        );
        return ResponseEntity.ok(questionsPage);
    }

    /**
     * Get questions for an exam attempt
     */
    @GetMapping("/examattempt/{attemptId}")
    public ResponseEntity<List<Questions>> getQuestionsForAttempt(@PathVariable String attemptId) {
        log.info("Fetch questions for exam attempt request | attemptId={}", attemptId);
        List<Questions> questions = questionsService.getQuestionsForAttempt(attemptId);
        log.info("Questions fetched for attempt | attemptId={} | questionsCount={}",
                attemptId,
                questions.size());
        return ResponseEntity.ok(questions);
    }

    /**
     * Get all questions for a specific exam
     */
    @GetMapping("/exam/{examId}")
    public ResponseEntity<List<Questions>> getQuestionsByExam(@PathVariable String examId) {
        log.info("Fetch questions for exam request | examId={}", examId);
        List<Questions> questions = questionsService.getQuestionsByExamId(examId);
        log.info("Questions fetched for exam | examId={} | questionsCount={}",
                examId,
                questions.size());
        return ResponseEntity.ok(questions);
    }

    /**
     * Deletes a question based on its ID.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteQuestion(@PathVariable String id) {
        log.info("Delete question request received | questionId={}", id);
        questionsService.deleteQuestionById(id);
        log.info("Question deleted successfully | questionId={}", id);
        return ResponseEntity.ok("Question deleted successfully with ID: " + id);
    }
}
