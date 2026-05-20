package com.example.demo.services;

import com.example.demo.dtos.ExamRequestDTO;
import com.example.demo.exceptions.ExamMustBeActiveException;
import com.example.demo.exceptions.InvalidExamDateException;
import com.example.demo.models.Exam;
import com.example.demo.repositories.ExamRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExamServiceTest {

    @Mock
    private ExamRepository examRepository;

    @InjectMocks
    private ExamService examService;

    private ExamRequestDTO validDto;
    private Exam exam;

    @BeforeEach
    void setup() {
        validDto = new ExamRequestDTO();
        validDto.setSubjectName("Maths");
        validDto.setDateOfExam(LocalDate.now().plusDays(1));
        validDto.setIsActive(true);

        exam = new Exam();
        exam.setId("E1");
        exam.setSubjectName("Maths");
    }



    @Test
    void createExam_success() {
        when(examRepository.save(any(Exam.class))).thenReturn(exam);

        Exam result = examService.createExam(validDto);

        assertThat(result).isSameAs(exam);
        verify(examRepository).save(any(Exam.class));
    }

    @Test
    void createExam_pastDate_throwsException() {
        validDto.setDateOfExam(LocalDate.now().minusDays(1));

        assertThatThrownBy(() -> examService.createExam(validDto))
                .isInstanceOf(InvalidExamDateException.class)
                .hasMessage("Exam date cannot be in the past");

        verifyNoInteractions(examRepository);
    }

    @Test
    void createExam_inactiveExam_throwsException() {
        validDto.setIsActive(false);

        assertThatThrownBy(() -> examService.createExam(validDto))
                .isInstanceOf(ExamMustBeActiveException.class)
                .hasMessage("Exam must be active");

        verifyNoInteractions(examRepository);
    }



    @Test
    void getAllExams_success() {
        when(examRepository.findAll()).thenReturn(List.of(exam));

        List<Exam> result = examService.getAllExams();

        assertThat(result).hasSize(1);
        verify(examRepository).findAll();
    }



    @Test
    void getAllExams_withNullSearch() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Exam> page = new PageImpl<>(List.of(exam));

        when(examRepository.findAll(pageable)).thenReturn(page);

        Page<Exam> result = examService.getAllExams(null, pageable);

        assertThat(result.getContent()).hasSize(1);
        verify(examRepository).findAll(pageable);
    }

    @Test
    void getAllExams_withEmptySearch() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Exam> page = new PageImpl<>(List.of(exam));

        when(examRepository.findAll(pageable)).thenReturn(page);

        Page<Exam> result = examService.getAllExams("   ", pageable);

        assertThat(result.getContent()).hasSize(1);
        verify(examRepository).findAll(pageable);
    }

    @Test
    void getAllExams_withSearch() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Exam> page = new PageImpl<>(List.of(exam));

        when(examRepository.findBySubjectNameContainingIgnoreCase("math", pageable))
                .thenReturn(page);

        Page<Exam> result = examService.getAllExams("math", pageable);

        assertThat(result.getContent()).hasSize(1);
        verify(examRepository)
                .findBySubjectNameContainingIgnoreCase("math", pageable);
    }



    @Test
    void getExamBySubjectName_success() {
        when(examRepository.findExamBySubjectName("Maths"))
                .thenReturn(Optional.of(exam));

        Exam result = examService.getExamBySubjectName("Maths");

        assertThat(result).isSameAs(exam);
        verify(examRepository).findExamBySubjectName("Maths");
    }

    @Test
    void getExamBySubjectName_notFound() {
        when(examRepository.findExamBySubjectName("Physics"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> examService.getExamBySubjectName("Physics"))
                .isInstanceOf(ExamMustBeActiveException.class)
                .hasMessage("Exam not found with subject: Physics");

        verify(examRepository).findExamBySubjectName("Physics");
    }



    @Test
    void deleteExamBySubjectName_success() {
        when(examRepository.findExamBySubjectName("Maths"))
                .thenReturn(Optional.of(exam));

        examService.deleteExamBySubjectName("Maths");

        verify(examRepository).delete(exam);
    }



    @Test
    void getExamWithQuestions_notImplemented() {
        assertThatThrownBy(() -> examService.getExamWithQuestions("E1"))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("Not implemented yet");
    }



    @Test
    void getExamById_success() {
        when(examRepository.findById("E1"))
                .thenReturn(Optional.of(exam));

        Exam result = examService.getExamById("E1");

        assertThat(result).isSameAs(exam);
        verify(examRepository).findById("E1");
    }

    @Test
    void getExamById_notFound() {
        when(examRepository.findById("E2"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> examService.getExamById("E2"))
                .isInstanceOf(ExamMustBeActiveException.class)
                .hasMessage("Exam not found with id: E2");

        verify(examRepository).findById("E2");
    }
}
