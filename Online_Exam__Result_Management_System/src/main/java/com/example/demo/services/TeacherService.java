package com.example.demo.services;

import com.example.demo.dtos.ExamResultsSummaryDTO;
import com.example.demo.dtos.QuestionRequestDTO;
import com.example.demo.exceptions.ExamMustBeActiveException;
import com.example.demo.exceptions.UnauthorizedException;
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
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service class for teacher-related operations.
 *
 * <p>
 * Handles teacher registration, authentication,
 * and adding questions to exams.
 * </p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TeacherService {

    /** Repository for teacher data */
    private final TeacherRepository teacherRepository;

    /** Repository for exam data */
    private final ExamRepository examRepository;

    /** Repository for questions data */
    private final QuestionsRepository questionsRepository;

    /** Repository for exam attempts data */
    private final ExamAttemptRepository examAttemptRepository;

    /**
     * Creates a new teacher.
     *
     * @param teacher teacher entity
     * @return saved teacher
     */
    public Teacher createTeacher(Teacher teacher) {
        return teacherRepository.save(teacher);
    }

    /**
     * Authenticates a teacher using credentials.
     *
     * @param teacherId teacher login ID
     * @param password teacher password
     * @return authenticated teacher
     * @throws UnauthorizedException if credentials are invalid or inactive
     */
    public Teacher login(String teacherId, String password) {
        log.info("Teacher login attempt for teacherId={}", teacherId);
        Optional<Teacher> teacherOpt = teacherRepository.findByTeacherId(teacherId);
        if (teacherOpt.isEmpty()) {
            throw new UnauthorizedException("Invalid teacher");
        }
        Teacher teacher = teacherOpt.get();
        if (!teacher.isActive()) {
            throw new UnauthorizedException("Teacher account is inactive");
        }
        if (teacher.getPassword() == null || !teacher.getPassword().equals(password)) {
            throw new UnauthorizedException("Invalid password");
        }
        return teacher;
    }

    /**
     * Get teacher information by teacher ID
     *
     * @param teacherId teacher login ID
     * @return teacher information
     * @throws UnauthorizedException if teacher not found
     */
    public Teacher getTeacherById(String teacherId) {
        log.info("Fetching teacher with ID: {}", teacherId);
        return teacherRepository.findByTeacherId(teacherId)
                .orElseThrow(() -> new UnauthorizedException("Teacher not found"));
    }

    /**
     * Adds questions to an exam by a teacher.
     *
     * @param teacherId teacher identifier
     * @param examId exam identifier
     * @param dtoList list of question details
     * @return list of saved questions
     * @throws UnauthorizedException if teacher is invalid or inactive
     * @throws ExamMustBeActiveException if exam does not exist
     */
    public List<Questions> addQuestions(
            String teacherId,
            String examId,
            List<QuestionRequestDTO> dtoList) {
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
     * Get exam results for a specific exam, sorted by accuracy (highest first).
     *
     * @param examId exam identifier
     * @return list of ExamResultsSummaryDTO sorted by accuracy descending
     * @throws ExamMustBeActiveException if exam does not exist
     */
    public List<ExamResultsSummaryDTO> getExamResults(String examId) {
        log.info("Fetching results for exam: {}", examId);
        
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ExamMustBeActiveException("Exam not found"));
        
        // Get the total number of questions for THIS exam only
        long totalQuestions = questionsRepository.findByExam_Id(examId).size();
        
        List<ExamAttempt> attempts = examAttemptRepository.findByExam(exam);
        
        List<ExamResultsSummaryDTO> results = attempts.stream()
                .map(attempt -> {
                    // Calculate accuracy as percentage (0-100)
                    Double accuracy = totalQuestions > 0 
                            ? (attempt.getScore() * 100.0) / totalQuestions 
                            : 0.0;
                    
                    // Round to 2 decimal places
                    Double roundedAccuracy = Math.round(accuracy * 100.0) / 100.0;
                    
                    log.debug("Student: {}, Score: {}, Total: {}, Accuracy: {}%", 
                            attempt.getStudent().getStudentName(),
                            attempt.getScore(),
                            totalQuestions,
                            roundedAccuracy);
                    
                    // Determine pass/fail status: if score < 5, student fails
                    Boolean passed = attempt.getScore() < 5 ? false : attempt.getPassed();
                    
                    return new ExamResultsSummaryDTO(
                            attempt.getStudent().getStudentName(),
                            attempt.getStudent().getRollNumber(),
                            attempt.getScore(),
                            (int) totalQuestions,
                            roundedAccuracy,
                            passed,
                            attempt.getSubmitted()
                    );
                })
                .sorted((a, b) -> Double.compare(b.getAccuracy(), a.getAccuracy())) // Sort by accuracy descending
                .toList();
        
        log.info("Found {} results for exam {}", results.size(), examId);
        return results;
    }
}
