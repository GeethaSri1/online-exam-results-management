/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 * This code is proprietary and confidential.
 * Unauthorized copying of this file, via any medium, is strictly prohibited.
 */

package com.example.demo.services;

import com.example.demo.dtos.ExamRequestDTO;
import com.example.demo.exceptions.ExamMustBeActiveException;
import com.example.demo.exceptions.InvalidExamDateException;
import com.example.demo.mapper.ExamMapper;
import com.example.demo.models.Exam;
import com.example.demo.models.Teacher;
import com.example.demo.repositories.ExamRepository;
import com.example.demo.repositories.TeacherRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class for exam operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ExamService {

    /** Repository for exam data */
    private final ExamRepository examRepository;

    private final TeacherRepository teacherRepository;
    /**
     * Create a new exam
     */
    public Exam createExam(ExamRequestDTO dto) {
        log.info("Request received to create exam");
        log.debug("ExamRequestDTO: subject={}, date={}, active={}",
                dto.getSubjectName(), dto.getDateOfExam(), dto.getIsActive());

        if (dto.getDateOfExam().isBefore(LocalDate.now())) {
            log.warn("Invalid exam date for subject={}", dto.getSubjectName());
            throw new InvalidExamDateException("Exam date cannot be in the past");
        }

        if (Boolean.FALSE.equals(dto.getIsActive())) {
            log.warn("Inactive exam creation blocked for subject={}", dto.getSubjectName());
            throw new ExamMustBeActiveException("Exam must be active");
        }

        Exam exam = ExamMapper.toEntity(dto);
        
        // Set defaults if not provided
        if (exam.getExamDuration() == null) {
            exam.setExamDuration(LocalTime.of(1, 0)); // Default: 1 hour
        }
        if (exam.getNoOfQuestions() == null) {
            exam.setNoOfQuestions(10); // Default: 10 questions
        }
        if (exam.getCutoffMarks() == null) {
            exam.setCutoffMarks(5); // Default: 50% (half of 10)
        }
        
        // Set teacher information from JWT context
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            String teacherId = authentication.getName(); // This is the userId from JWT
            exam.setCreatedByTeacherId(teacherId);
            
            // Fetch teacher name from database using teacherId (not MongoDB id)
            Optional<Teacher> teacher = teacherRepository.findByTeacherId(teacherId);
            if (teacher.isPresent()) {
                exam.setCreatedByTeacherName(teacher.get().getName());
                log.debug("Exam creator set to: {} ({})", teacher.get().getName(), teacherId);
            } else {
                // If teacher not found, use the teacher name from DTO if provided
                if (dto.getCreatedByTeacherName() != null) {
                    exam.setCreatedByTeacherName(dto.getCreatedByTeacherName());
                } else {
                    exam.setCreatedByTeacherName("Unknown Teacher");
                }
                log.warn("Teacher not found for teacherId: {}", teacherId);
            }
        }
        
        Exam savedExam = examRepository.save(exam);
        log.info("Exam created successfully with id={}", savedExam.getId());
        return savedExam;
    }

    /**
     * Get all exams
     */
    public List<Exam> getAllExams() {
        log.info("Fetching all exams");
        return examRepository.findAll();
    }

    /**
     * Get exams with pagination
     */
    public Page<Exam> getAllExams(String search, Pageable pageable) {
        log.info("Fetching exams with pagination and search");
        if (search == null || search.trim().isEmpty()) {
            return examRepository.findAll(pageable);
        }
        return examRepository.findBySubjectNameContainingIgnoreCase(search.trim(), pageable);
    }


    /**
     * Get exam by subject name
     */
    public Exam getExamBySubjectName(String subjectName) {
        log.info("Fetching exam by subject={}", subjectName);
        return examRepository.findExamBySubjectName(subjectName)
                .orElseThrow(() -> new ExamMustBeActiveException("Exam not found with subject: " + subjectName));
    }

    /**
     * Delete exam by subject name
     */
    public void deleteExamBySubjectName(String subjectName) {
        log.info("Deleting exam with subject={}", subjectName);
        examRepository.delete(getExamBySubjectName(subjectName));
    }

    /**
     * Delete exam by ID
     */
    public void deleteExamById(String examId) {
        log.info("Deleting exam with id={}", examId);
        Exam exam = getExamById(examId);
        examRepository.delete(exam);
        log.info("Exam deleted successfully with id={}", examId);
    }

    /**
     * Get exam with questions
     */
    public Exam getExamWithQuestions(String examId) {
        log.error("getExamWithQuestions not implemented, examId={}", examId);
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * Get exam by ID
     */
    public Exam getExamById(String examId) {
        return examRepository.findById(examId)
                .orElseThrow(() -> new ExamMustBeActiveException("Exam not found with id: " + examId));
    }

}
