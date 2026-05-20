package com.example.demo.services;

import com.example.demo.dtos.StudentRequestDTO;
import com.example.demo.dtos.StudentResponseDTO;
import com.example.demo.exceptions.StudentMustBeActiveException;
import com.example.demo.models.Student;
import com.example.demo.repositories.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("StudentService Tests")
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;
    @InjectMocks
    private StudentService studentService;

    private Student testStudent;

    @BeforeEach
    void setUp() {
        testStudent = new Student();
        testStudent.setId("1");
        testStudent.setRollNumber("21MH1A001");
        testStudent.setStudentName("John Doe");
        testStudent.setEmail("john@example.com");
        testStudent.setActive(true);
    }

    @Test
    @DisplayName("Should successfully register a new student")
    void testRegisterStudent_Success() {
        StudentRequestDTO dto = new StudentRequestDTO();
        dto.setRollNumber("21MH1A001");
        dto.setStudentName("John Doe");
        dto.setEmail("john@example.com");

        when(studentRepository.save(any(Student.class))).thenReturn(testStudent);

        StudentResponseDTO response = studentService.registerStudent(dto);
        assertNotNull(response);
        assertEquals("John Doe", response.getStudentName());
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    @DisplayName("Should retrieve all students successfully")
    void testGetAllStudents_Success() {
        List<Student> students = List.of(testStudent);
        when(studentRepository.findAll()).thenReturn(students);

        List<Student> result = studentService.getAllStudents();
        assertEquals(1, result.size());
        assertEquals("21MH1A001", result.get(0).getRollNumber());
        verify(studentRepository).findAll();
    }

    @Test
    @DisplayName("Should retrieve students with pagination")
    void testGetAllStudents_WithPagination() {
        Page<Student> page = new PageImpl<>(List.of(testStudent));
        Pageable pageable = PageRequest.of(0, 10);
        when(studentRepository.findAll(pageable)).thenReturn(page);

        Page<Student> result = studentService.getAllStudents(pageable);
        assertEquals(1, result.getContent().size());
        assertEquals("21MH1A001", result.getContent().get(0).getRollNumber());
    }

    @Test
    @DisplayName("Should retrieve active student by roll number")
    void testGetStudentByRollNumber_Success() {
        when(studentRepository.findByRollNumber("21MH1A001")).thenReturn(Optional.of(testStudent));

        Student result = studentService.getStudentByRollNumber("21MH1A001");
        assertNotNull(result);
        assertEquals("John Doe", result.getStudentName());
        assertTrue(result.isActive());
    }

    @Test
    @DisplayName("Should throw exception when student roll number not found")
    void testGetStudentByRollNumber_NotFound() {
        when(studentRepository.findByRollNumber("INVALID")).thenReturn(Optional.empty());

        assertThrows(StudentMustBeActiveException.class, () -> {
            studentService.getStudentByRollNumber("INVALID");
        });
    }

    @Test
    @DisplayName("Should throw exception when student is inactive")
    void testGetStudentByRollNumber_InactiveStudent() {
        testStudent.setActive(false);
        when(studentRepository.findByRollNumber("21MH1A001")).thenReturn(Optional.of(testStudent));

        assertThrows(StudentMustBeActiveException.class, () -> {
            studentService.getStudentByRollNumber("21MH1A001");
        });
    }

    @Test
    @DisplayName("Should login student successfully with correct credentials")
    void testLogin_Success() {
        when(studentRepository.findByRollNumber("21MH1A001")).thenReturn(Optional.of(testStudent));

        Student result = studentService.login("21MH1A001", "john@example.com");
        assertNotNull(result);
        assertEquals("21MH1A001", result.getRollNumber());
    }

    @Test
    @DisplayName("Should throw exception on login with invalid email")
    void testLogin_InvalidEmail() {
        when(studentRepository.findByRollNumber("21MH1A001")).thenReturn(Optional.of(testStudent));

        assertThrows(StudentMustBeActiveException.class, () -> {
            studentService.login("21MH1A001", "wrong@example.com");
        });
    }

    @Test
    @DisplayName("Should throw exception on login when student not found")
    void testLogin_StudentNotFound() {
        when(studentRepository.findByRollNumber("INVALID")).thenReturn(Optional.empty());

        assertThrows(StudentMustBeActiveException.class, () -> {
            studentService.login("INVALID", "email@example.com");
        });
    }

    @Test
    @DisplayName("Should delete student by roll number successfully")
    void testDeleteByRollNumber_Success() {
        when(studentRepository.findByRollNumber("21MH1A001")).thenReturn(Optional.of(testStudent));

        studentService.deleteByRollNumber("21MH1A001");
        verify(studentRepository).delete(testStudent);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent student")
    void testDeleteByRollNumber_NotFound() {
        when(studentRepository.findByRollNumber("INVALID")).thenReturn(Optional.empty());

        assertThrows(StudentMustBeActiveException.class, () -> {
            studentService.deleteByRollNumber("INVALID");
        });
    }
}
