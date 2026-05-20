/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 * This code is proprietary and confidential.
 * Unauthorized copying or distribution of this file is strictly prohibited.
 */

package com.example.demo.controllers;

import com.example.demo.dtos.ExamRequestDTO;
import com.example.demo.models.Exam;
import com.example.demo.services.ExamService;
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
 * Controller class for Exam APIs.
 * Handles creating, fetching, and deleting exams.
 */
@RestController
@RequestMapping("/exams")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
public class ExamController {

    /**
     * Service layer dependency for exam-related operations.
     */
    private final ExamService examService;

    /**
     * Create a new exam
     */
    @PostMapping
    public ResponseEntity<Exam> addExam(@RequestBody ExamRequestDTO dto) {
        log.info("Create exam request received | subject={}", dto.getSubjectName());
        Exam exam = examService.createExam(dto);
        log.info("Exam created successfully | examId={} | subject={}",
                exam.getId(),
                exam.getSubjectName());
        return new ResponseEntity<>(exam, HttpStatus.CREATED);
    }

    /**
     * Get all exams (no pagination)
     */
    @GetMapping
    public ResponseEntity<List<Exam>> getAllExams() {
        log.info("Fetch all exams request received");
        List<Exam> exams = examService.getAllExams();
        log.info("Fetched {} exams successfully", exams.size());
        return ResponseEntity.ok(exams);
    }

    /**
     * Get all exams with pagination and sorting
     */
    @GetMapping("/paged")
    public ResponseEntity<Page<Exam>> getAllExamsPaged(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "asc") String sortBy) {
        log.info("Fetch paged exams request | search={} | page={} | size={} | sortBy={}",
                search,
                page,
                size,
                sortBy);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        Page<Exam> examPage = examService.getAllExams(search, pageable);
        log.info(
                "Paged exams fetched | totalElements={} | totalPages={}",
                examPage.getTotalElements(),
                examPage.getTotalPages());
        return ResponseEntity.ok(examPage);
    }

    /**
     * Get exam by subject name
     */
    @GetMapping("/subject/{subjectName}")
    public ResponseEntity<Exam> getExamBySubject(@PathVariable String subjectName) {
        log.info("Fetch exam by subject request | subjectName={}", subjectName);
        Exam exam = examService.getExamBySubjectName(subjectName);
        log.info("Exam fetched successfully | examId={} | subject={}",
                exam.getId(),
                exam.getSubjectName());
        return ResponseEntity.ok(exam);
    }

    /**
     * Get exam with questions using examId
     */
    @GetMapping("/{examId}")
    public ResponseEntity<Exam> getExamWithQuestions(@PathVariable String examId) {
        log.info("Fetch exam with questions request | examId={}", examId);
        Exam exam = examService.getExamWithQuestions(examId);
        log.info("Exam with questions fetched | examId={} | questionsCount={}", examId);
        return ResponseEntity.ok(exam);
    }

    /**
     * Delete exam by subject name
     */
    @DeleteMapping("/{subjectName}")
    public ResponseEntity<String> deleteExam(@PathVariable String subjectName) {
        log.info("Delete exam request received | subjectName={}", subjectName);
        examService.deleteExamBySubjectName(subjectName);
        log.info("Exam deleted successfully | subjectName={}", subjectName);
        return ResponseEntity.ok("Exam deleted successfully with subject: " + subjectName);
    }

    /**
     * Delete exam by exam ID
     */
    @DeleteMapping("/id/{examId}")
    public ResponseEntity<String> deleteExamById(@PathVariable String examId) {
        log.info("Delete exam request received | examId={}", examId);
        examService.deleteExamById(examId);
        log.info("Exam deleted successfully | examId={}", examId);
        return ResponseEntity.ok("Exam deleted successfully with ID: " + examId);
    }


}
