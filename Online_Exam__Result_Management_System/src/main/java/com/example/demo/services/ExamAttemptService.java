package com.example.demo.services;

import com.example.demo.dtos.QuestionReviewDTO;
import com.example.demo.dtos.ResultDTO;
import com.example.demo.exceptions.*;
import com.example.demo.mapper.ExamAttemptMapper;
import com.example.demo.models.Exam;
import com.example.demo.models.ExamAttempt;
import com.example.demo.models.Questions;
import com.example.demo.models.Student;
import com.example.demo.repositories.ExamAttemptRepository;
import com.example.demo.repositories.QuestionsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExamAttemptService {

    private static final String ATTEMPT_NOT_FOUND = "Attempt not found";

    private final ExamAttemptRepository examAttemptRepository;
    private final QuestionsRepository questionsRepository;

    /**
     * Start an exam attempt.
     */
    public ExamAttempt startExam(Student student, Exam exam) {
        if (student == null) {
            throw new StudentMustBeActiveException("Student details must be provided");
        }
        if (exam == null) {
            throw new ExamMustBeActiveException("Exam must be provided to start attempt");
        }
        examAttemptRepository.findByStudentAndExam(student, exam)
                .ifPresent(a -> {
                    throw new NoMultipleAttemptsException("Exam Already Attempted");
                });
        if (!Boolean.TRUE.equals(exam.getIsActive())) {
            throw new ExamMustBeActiveException("Cannot attempt an inactive exam");
        }
        if (exam.getDateOfExam().isBefore(LocalDate.now())) {
            throw new NoLateRegistrationException("Exam time expired");
        }
        ExamAttempt attempt = ExamAttemptMapper.toEntity(student, exam);
        return examAttemptRepository.save(attempt);
    }

    /**
     * Submit an exam attempt.
     */
    public ExamAttempt submitExam(String attemptId, List<String> answers) {
        ExamAttempt attempt = examAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new AttemptNotFoundException(ATTEMPT_NOT_FOUND));
        if (Boolean.TRUE.equals(attempt.getSubmitted())) {
            throw new ExamAlreadySubmittedException("Exam already submitted");
        }
        List<Questions> questions =
                questionsRepository.findByExam_Id(attempt.getExam().getId());
        int score = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (i < answers.size() && questions.get(i).getCorrectAnswer().equals(answers.get(i))) {
                score++;
            }
        }
        boolean passed = !questions.isEmpty() && score >= Math.ceil(questions.size() / 2.0);

        attempt.setAnswers(answers);
        attempt.setScore(score);
        attempt.setPassed(passed);
        attempt.setSubmitted(true);

        return examAttemptRepository.save(attempt);
    }

    /**
     * Get result of an exam attempt.
     */
    public ResultDTO getResult(String attemptId) {

        ExamAttempt attempt = examAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new AttemptNotFoundException(ATTEMPT_NOT_FOUND));
        int totalQuestions = questionsRepository.findByExam_Id(attempt.getExam().getId()).size();
        return new ResultDTO(attempt.getScore(), totalQuestions);
    }

    /**
     * Get question-wise review of an exam attempt.
     */
    public List<QuestionReviewDTO> getReview(String attemptId) {

        ExamAttempt attempt = examAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new AttemptNotFoundException(ATTEMPT_NOT_FOUND));

        List<Questions> questions =
                questionsRepository.findByExam_Id(attempt.getExam().getId());

        List<String> answers =
                attempt.getAnswers() == null ? List.of() : attempt.getAnswers();

        List<QuestionReviewDTO> reviewList = new ArrayList<>();

        for (int i = 0; i < questions.size(); i++) {
            Questions q = questions.get(i);

            QuestionReviewDTO dto = new QuestionReviewDTO();
            dto.setQuestionText(q.getQuestionText());
            dto.setOptionA(q.getOptionA());
            dto.setOptionB(q.getOptionB());
            dto.setOptionC(q.getOptionC());
            dto.setOptionD(q.getOptionD());
            dto.setCorrectAnswer(q.getCorrectAnswer());
            dto.setSelectedAnswer(i < answers.size() ? answers.get(i) : "");

            reviewList.add(dto);
        }

        return reviewList;
    }
}
