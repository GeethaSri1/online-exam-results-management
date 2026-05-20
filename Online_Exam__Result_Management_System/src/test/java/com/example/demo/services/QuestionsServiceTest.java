package com.example.demo.services;

import com.example.demo.dtos.QuestionRequestDTO;
import com.example.demo.exceptions.*;
import com.example.demo.models.Exam;
import com.example.demo.models.ExamAttempt;
import com.example.demo.models.Questions;
import com.example.demo.models.Teacher;
import com.example.demo.repositories.ExamAttemptRepository;
import com.example.demo.repositories.ExamRepository;
import com.example.demo.repositories.QuestionsRepository;
import com.example.demo.repositories.TeacherRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuestionsServiceTest {

    @Mock
    QuestionsRepository questionsRepository;

    @Mock
    ExamRepository examRepository;

    @Mock
    ExamAttemptRepository examAttemptRepository;

    @Mock
    TeacherRepository teacherRepository;

    @InjectMocks
    QuestionsService questionsService;

    Teacher activeTeacher;
    Teacher inactiveTeacher;
    Exam exam;
    Questions question;
    ExamAttempt attempt;

    @BeforeEach
    void setup() {
        activeTeacher = new Teacher();
        activeTeacher.setTeacherId("T1");
        activeTeacher.setActive(true);

        inactiveTeacher = new Teacher();
        inactiveTeacher.setTeacherId("T2");
        inactiveTeacher.setActive(false);

        exam = new Exam();
        exam.setId("E1");

        question = new Questions();
        question.setId("Q1");
        question.setExam(exam);

        attempt = new ExamAttempt();
        attempt.setId("A1");
        attempt.setExam(exam);
        attempt.setSubmitted(false);
    }

    @Test
    void addQuestions_success() {
        QuestionRequestDTO dto = new QuestionRequestDTO();
        dto.setQuestionText("Q1");
        dto.setOptionA("A");
        dto.setOptionB("B");
        dto.setOptionC("C");
        dto.setOptionD("D");
        dto.setCorrectAnswer("A");

        when(teacherRepository.findByTeacherId("T1")).thenReturn(Optional.of(activeTeacher));
        when(examRepository.findById("E1")).thenReturn(Optional.of(exam));
        when(questionsRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<Questions> result =
                questionsService.addQuestions("T1", "E1", List.of(dto));

        assertEquals(1, result.size());
    }

    @Test
    void addQuestions_invalidTeacher() {
        when(teacherRepository.findByTeacherId("X")).thenReturn(Optional.empty());

        Executable action = () -> questionsService.addQuestions("X", "E1", List.of());

        UnauthorizedException ex =
                assertThrows(UnauthorizedException.class, action);

        assertEquals("Invalid teacher", ex.getMessage());
    }

    @Test
    void addQuestions_inactiveTeacher() {
        when(teacherRepository.findByTeacherId("T2")).thenReturn(Optional.of(inactiveTeacher));

        Executable action = () -> questionsService.addQuestions("T2", "E1", List.of());

        UnauthorizedException ex =
                assertThrows(UnauthorizedException.class, action);

        assertEquals("Teacher not active", ex.getMessage());
    }

    @Test
    void addQuestions_examNotFound() {
        when(teacherRepository.findByTeacherId("T1")).thenReturn(Optional.of(activeTeacher));
        when(examRepository.findById("E1")).thenReturn(Optional.empty());

        Executable action = () -> questionsService.addQuestions("T1", "E1", List.of());

        ExamMustBeActiveException ex =
                assertThrows(ExamMustBeActiveException.class, action);

        assertEquals("Exam not found", ex.getMessage());
    }

    @Test
    void getAllQuestions_success() {
        when(questionsRepository.findAll()).thenReturn(List.of(question));

        List<Questions> result = questionsService.getAllQuestions();

        assertEquals(1, result.size());
    }

    @Test
    void getAllQuestions_withPagination() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Questions> page = new PageImpl<>(List.of(question));

        when(questionsRepository.findAll(pageable)).thenReturn(page);

        Page<Questions> result = questionsService.getAllQuestions(pageable);

        assertEquals(1, result.getContent().size());
    }

    @Test
    void getQuestionsForAttempt_success() {
        when(examAttemptRepository.findById("A1")).thenReturn(Optional.of(attempt));
        when(questionsRepository.findByExam_Id("E1")).thenReturn(List.of(question));

        List<Questions> result = questionsService.getQuestionsForAttempt("A1");

        assertEquals(1, result.size());
    }

    @Test
    void getQuestionsForAttempt_attemptNotFound() {
        when(examAttemptRepository.findById("X")).thenReturn(Optional.empty());

        Executable action = () -> questionsService.getQuestionsForAttempt("X");

        AttemptNotFoundException ex =
                assertThrows(AttemptNotFoundException.class, action);

        assertEquals("Attempt not found", ex.getMessage());
    }

    @Test
    void getQuestionsForAttempt_examAlreadySubmitted() {
        attempt.setSubmitted(true);
        when(examAttemptRepository.findById("A1")).thenReturn(Optional.of(attempt));

        Executable action = () -> questionsService.getQuestionsForAttempt("A1");

        ExamAlreadySubmittedException ex =
                assertThrows(ExamAlreadySubmittedException.class, action);

        assertEquals("Exam already submitted", ex.getMessage());
    }

    @Test
    void deleteQuestionById_success() {
        when(questionsRepository.findById("Q1")).thenReturn(Optional.of(question));

        questionsService.deleteQuestionById("Q1");

        verify(questionsRepository).delete(question);
    }

    @Test
    void deleteQuestionById_notFound() {
        when(questionsRepository.findById("X")).thenReturn(Optional.empty());

        Executable action = () -> questionsService.deleteQuestionById("X");

        NoMultipleAttemptsException ex =
                assertThrows(NoMultipleAttemptsException.class, action);

        assertEquals("Question not found with id: X", ex.getMessage());
    }
}
