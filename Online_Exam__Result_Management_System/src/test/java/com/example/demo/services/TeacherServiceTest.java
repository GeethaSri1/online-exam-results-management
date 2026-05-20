package com.example.demo.services;

import com.example.demo.dtos.QuestionRequestDTO;
import com.example.demo.exceptions.ExamMustBeActiveException;
import com.example.demo.exceptions.UnauthorizedException;
import com.example.demo.models.Exam;
import com.example.demo.models.Questions;
import com.example.demo.models.Teacher;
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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeacherServiceTest {

    @Mock
    TeacherRepository teacherRepository;

    @Mock
    ExamRepository examRepository;

    @Mock
    QuestionsRepository questionsRepository;

    @InjectMocks
    TeacherService teacherService;
    Teacher activeTeacher;
    Teacher inactiveTeacher;
    Exam exam;

    @BeforeEach
    void setup() {
        activeTeacher = new Teacher();
        activeTeacher.setTeacherId("T1");
        activeTeacher.setPassword("pass");
        activeTeacher.setActive(true);

        inactiveTeacher = new Teacher();
        inactiveTeacher.setTeacherId("T2");
        inactiveTeacher.setPassword("pass");
        inactiveTeacher.setActive(false);

        exam = new Exam();
        exam.setId("E1");
    }

    @Test
    void createTeacher_success() {
        Teacher teacher = new Teacher();
        teacher.setTeacherId("T3");

        when(teacherRepository.save(teacher)).thenReturn(teacher);

        Teacher result = teacherService.createTeacher(teacher);

        assertEquals("T3", result.getTeacherId());
    }

    @Test
    void login_invalidTeacher() {
        when(teacherRepository.findByTeacherId("X")).thenReturn(Optional.empty());

        Executable action = () -> teacherService.login("X", "pass");

        UnauthorizedException ex =
                assertThrows(UnauthorizedException.class, action);

        assertEquals("Invalid teacher", ex.getMessage());
    }

    @Test
    void login_inactiveTeacher() {
        when(teacherRepository.findByTeacherId("T2")).thenReturn(Optional.of(inactiveTeacher));

        Executable action = () -> teacherService.login("T2", "pass");

        UnauthorizedException ex =
                assertThrows(UnauthorizedException.class, action);

        assertEquals("Teacher account is inactive", ex.getMessage());
    }

    @Test
    void login_wrongPassword() {
        when(teacherRepository.findByTeacherId("T1")).thenReturn(Optional.of(activeTeacher));

        Executable action = () -> teacherService.login("T1", "wrong");

        UnauthorizedException ex =
                assertThrows(UnauthorizedException.class, action);

        assertEquals("Invalid password", ex.getMessage());
    }

    @Test
    void login_success() {
        when(teacherRepository.findByTeacherId("T1")).thenReturn(Optional.of(activeTeacher));

        Teacher result = teacherService.login("T1", "pass");

        assertEquals("T1", result.getTeacherId());
    }


    @Test
    void addQuestions_invalidTeacher() {
        when(teacherRepository.findByTeacherId("X")).thenReturn(Optional.empty());

        Executable action =
                () -> teacherService.addQuestions("X", "E1", List.of());

        UnauthorizedException ex =
                assertThrows(UnauthorizedException.class, action);

        assertEquals("Invalid teacher", ex.getMessage());
    }

    @Test
    void addQuestions_inactiveTeacher() {
        when(teacherRepository.findByTeacherId("T2")).thenReturn(Optional.of(inactiveTeacher));

        Executable action =
                () -> teacherService.addQuestions("T2", "E1", List.of());

        UnauthorizedException ex =
                assertThrows(UnauthorizedException.class, action);

        assertEquals("Teacher not active", ex.getMessage());
    }

    @Test
    void addQuestions_examNotFound() {
        when(teacherRepository.findByTeacherId("T1")).thenReturn(Optional.of(activeTeacher));
        when(examRepository.findById("E1")).thenReturn(Optional.empty());

        Executable action =
                () -> teacherService.addQuestions("T1", "E1", List.of());

        ExamMustBeActiveException ex =
                assertThrows(ExamMustBeActiveException.class, action);

        assertEquals("Exam not found", ex.getMessage());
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
                teacherService.addQuestions("T1", "E1", List.of(dto));

        assertEquals(1, result.size());
    }
}
