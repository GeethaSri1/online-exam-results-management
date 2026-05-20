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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExamAttemptServiceTest {

    @Mock
    private ExamAttemptRepository examAttemptRepository;

    @Mock
    private QuestionsRepository questionsRepository;

    @InjectMocks
    private ExamAttemptService examAttemptService;

    private Student student;
    private Exam exam;
    private ExamAttempt attempt;

    @BeforeEach
    void setup() {
        student = new Student();
        student.setId("S1");

        exam = new Exam();
        exam.setId("E1");
        exam.setIsActive(true);
        exam.setDateOfExam(LocalDate.now().plusDays(1));

        attempt = new ExamAttempt();
        attempt.setId("A1");
        attempt.setStudent(student);
        attempt.setExam(exam);
        attempt.setSubmitted(false);
    }


    @Test
    void startExam_success() {

        when(examAttemptRepository.findByStudentAndExam(student, exam))
                .thenReturn(Optional.empty());
        when(examAttemptRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        try (MockedStatic<ExamAttemptMapper> mockedMapper =
                     mockStatic(ExamAttemptMapper.class)) {

            mockedMapper.when(() -> ExamAttemptMapper.toEntity(student, exam))
                    .thenReturn(attempt);

            ExamAttempt result =
                    examAttemptService.startExam(student, exam);

            assertNotNull(result);
        }
    }

    @Test
    void startExam_studentNull_shouldThrow() {
        assertThrows(
                StudentMustBeActiveException.class,
                () -> examAttemptService.startExam(null, exam)
        );
    }

    @Test
    void startExam_examNull_shouldThrow() {
        assertThrows(
                ExamMustBeActiveException.class,
                () -> examAttemptService.startExam(student, null)
        );
    }

    @Test
    void startExam_multipleAttempt_shouldThrow() {
        when(examAttemptRepository.findByStudentAndExam(student, exam))
                .thenReturn(Optional.of(attempt));

        assertThrows(
                NoMultipleAttemptsException.class,
                () -> examAttemptService.startExam(student, exam)
        );
    }

    @Test
    void startExam_inactiveExam_shouldThrow() {
        exam.setIsActive(false);

        when(examAttemptRepository.findByStudentAndExam(student, exam))
                .thenReturn(Optional.empty());

        assertThrows(
                ExamMustBeActiveException.class,
                () -> examAttemptService.startExam(student, exam)
        );
    }

    @Test
    void startExam_lateRegistration_shouldThrow() {
        exam.setDateOfExam(LocalDate.now().minusDays(1));

        when(examAttemptRepository.findByStudentAndExam(student, exam))
                .thenReturn(Optional.empty());

        assertThrows(
                NoLateRegistrationException.class,
                () -> examAttemptService.startExam(student, exam)
        );
    }


    @Test
    void submitExam_success_shouldPass() {

        Questions q = new Questions();
        q.setCorrectAnswer("A");

        when(examAttemptRepository.findById("A1"))
                .thenReturn(Optional.of(attempt));
        when(questionsRepository.findByExam_Id("E1"))
                .thenReturn(List.of(q));
        when(examAttemptRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        List<String> answers = List.of("A");

        ExamAttempt result =
                examAttemptService.submitExam("A1", answers);

        assertEquals(1, result.getScore());
        assertTrue(result.getPassed());
        assertTrue(result.getSubmitted());
    }

    @Test
    void submitExam_wrongAnswers_shouldFail() {

        Questions q = new Questions();
        q.setCorrectAnswer("A");

        when(examAttemptRepository.findById("A1"))
                .thenReturn(Optional.of(attempt));
        when(questionsRepository.findByExam_Id("E1"))
                .thenReturn(List.of(q));
        when(examAttemptRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        List<String> answers = List.of("B");

        ExamAttempt result =
                examAttemptService.submitExam("A1", answers);

        assertFalse(result.getPassed());
    }

    @Test
    void submitExam_noQuestions_shouldFail() {

        when(examAttemptRepository.findById("A1"))
                .thenReturn(Optional.of(attempt));
        when(questionsRepository.findByExam_Id("E1"))
                .thenReturn(List.of());
        when(examAttemptRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        List<String> answers = List.of();

        ExamAttempt result =
                examAttemptService.submitExam("A1", answers);

        assertFalse(result.getPassed());
    }

    @Test
    void submitExam_alreadySubmitted_shouldThrow() {

        attempt.setSubmitted(true);

        when(examAttemptRepository.findById("A1"))
                .thenReturn(Optional.of(attempt));

        List<String> answers = List.of("A");

        assertThrows(
                ExamAlreadySubmittedException.class,
                () -> examAttemptService.submitExam("A1", answers)
        );
    }

    @Test
    void submitExam_attemptNotFound_shouldThrow() {

        when(examAttemptRepository.findById("A1"))
                .thenReturn(Optional.empty());

        List<String> answers = List.of("A");

        assertThrows(
                AttemptNotFoundException.class,
                () -> examAttemptService.submitExam("A1", answers)
        );
    }



    @Test
    void getResult_success() {

        attempt.setScore(2);

        when(examAttemptRepository.findById("A1"))
                .thenReturn(Optional.of(attempt));
        when(questionsRepository.findByExam_Id("E1"))
                .thenReturn(List.of(new Questions(), new Questions()));

        ResultDTO result =
                examAttemptService.getResult("A1");

        assertEquals(2, result.getScore());
        assertEquals(2, result.getTotalQuestions());
    }

    @Test
    void getResult_attemptNotFound_shouldThrow() {

        when(examAttemptRepository.findById("A1"))
                .thenReturn(Optional.empty());

        assertThrows(
                AttemptNotFoundException.class,
                () -> examAttemptService.getResult("A1")
        );
    }



    @Test
    void getReview_success() {

        Questions q = new Questions();
        q.setQuestionText("Q1");
        q.setOptionA("A");
        q.setOptionB("B");
        q.setOptionC("C");
        q.setOptionD("D");
        q.setCorrectAnswer("A");

        attempt.setAnswers(List.of("A"));

        when(examAttemptRepository.findById("A1"))
                .thenReturn(Optional.of(attempt));
        when(questionsRepository.findByExam_Id("E1"))
                .thenReturn(List.of(q));

        List<QuestionReviewDTO> review =
                examAttemptService.getReview("A1");

        assertEquals(1, review.size());
        assertEquals("A", review.get(0).getSelectedAnswer());
    }

    @Test
    void getReview_attemptNotFound_shouldThrow() {

        when(examAttemptRepository.findById("A1"))
                .thenReturn(Optional.empty());

        assertThrows(
                AttemptNotFoundException.class,
                () -> examAttemptService.getReview("A1")
        );
    }
}
