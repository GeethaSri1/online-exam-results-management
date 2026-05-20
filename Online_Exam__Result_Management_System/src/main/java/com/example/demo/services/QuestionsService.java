/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 * This code is proprietary and confidential.
 * Unauthorized copying of this file, via any medium, is strictly prohibited.
 */
package com.example.demo.services;

import com.example.demo.dtos.QuestionRequestDTO;
import com.example.demo.exceptions.*;
import com.example.demo.mapper.QuestionMapper;
import com.example.demo.models.Exam;
import com.example.demo.models.ExamAttempt;
import com.example.demo.models.Questions;
import com.example.demo.models.Teacher;
import com.example.demo.repositories.ExamAttemptRepository;
import com.example.demo.repositories.ExamRepository;
import com.example.demo.repositories.QuestionsRepository;
import com.example.demo.repositories.TeacherRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * Service class for question-related operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class QuestionsService {

    /** Repository for questions */
    private final QuestionsRepository questionsRepository;
    /** Repository for exams */
    private final ExamRepository examRepository;
    /** Repository for exam attempts */
    private final ExamAttemptRepository examAttemptRepository;
    /** Repository for teachers  */
    private final TeacherRepository teacherRepository;


    /**
     * Add questions to an exam
     */
    public List<Questions> addQuestions(String teacherId, String examId, List<QuestionRequestDTO> dtoList) {
        Teacher teacher = teacherRepository.findByTeacherId(teacherId)
                .orElseThrow(() -> new UnauthorizedException("Invalid teacher"));

        if (!teacher.isActive()) {
            throw new UnauthorizedException("Teacher not active");
        }

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ExamMustBeActiveException("Exam not found"));

        List<Questions> questions = dtoList.stream().map(dto -> {
            Questions q = new Questions();
            q.setExam(exam);
            q.setQuestionText(dto.getQuestionText());
            q.setOptionA(dto.getOptionA());
            q.setOptionB(dto.getOptionB());
            q.setOptionC(dto.getOptionC());
            q.setOptionD(dto.getOptionD());
            q.setCorrectAnswer(dto.getCorrectAnswer());
            return q;
        }).toList();

        return questionsRepository.saveAll(questions);
    }


    /**
     * Get all questions without pagination
     */
    public List<Questions> getAllQuestions() {
        log.info("Fetching all questions");
        return questionsRepository.findAll();
    }

    /**
     * Get all questions with Pagination
     */
    public Page<Questions> getAllQuestions(Pageable pageable) {
        log.info("Fetching questions with pagination");
        return questionsRepository.findAll(pageable);
    }

    /**
     * Get questions for an exam attempt
     */
    public List<Questions> getQuestionsForAttempt(String attemptId) {
        log.info("Fetching questions for attemptId={}", attemptId);
        ExamAttempt attempt = examAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new AttemptNotFoundException("Attempt not found"));
        if (Boolean.TRUE.equals(attempt.getSubmitted())) {
            throw new ExamAlreadySubmittedException("Exam already submitted");
        }
        List<Questions> questions = questionsRepository.findByExam_Id(attempt.getExam().getId());
        log.info("Fetched {} questions for attemptId={}", questions.size(), attemptId);
        return questions;
    }

    /**
     * Get all questions for a specific exam ID
     */
    public List<Questions> getQuestionsByExamId(String examId) {
        log.info("Fetching questions for examId={}", examId);
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ExamMustBeActiveException("Exam not found with id: " + examId));
        List<Questions> questions = questionsRepository.findByExam_Id(examId);
        log.info("Fetched {} questions for examId={}", questions.size(), examId);
        return questions;
    }


    /**
     * Delete question by ID
     */
    public void deleteQuestionById(String id) {
        log.info("Deleting question id={}", id);
        Questions question = questionsRepository.findById(id)
                .orElseThrow(() -> new NoMultipleAttemptsException("Question not found with id: " + id));
        questionsRepository.delete(question);
        log.info("Question deleted successfully id={}", id);
    }
}
