/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 * This code is proprietary and confidential.
 * Unauthorized copying of this file, via any medium, is strictly prohibited.
 */

package com.example.demo.services;

import com.example.demo.dtos.StudentRequestDTO;
import com.example.demo.dtos.StudentResponseDTO;
import com.example.demo.exceptions.StudentMustBeActiveException;
import com.example.demo.mapper.StudentMapper;
import com.example.demo.models.Student;
import com.example.demo.repositories.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service class for student operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StudentService {

    /** Repository for student data access */
    private final StudentRepository studentRepository;

    /**
     * Register a new student
     */
    public StudentResponseDTO registerStudent(StudentRequestDTO dto) {
        log.info("Registering student with rollNumber={}", dto.getRollNumber());
        Student student = StudentMapper.toEntity(dto);
        Student saved = studentRepository.save(student);
        log.info("Student registered successfully with id={}", saved.getId());
        return StudentMapper.toResponse(saved);
    }

    /**
     * Get all students without pagination
     */
    public List<Student> getAllStudents() {
        log.debug("Fetching all students");
        return studentRepository.findAll();
    }


    /**
     * Get active student with pagination
     */
    public Page<Student> getAllStudents(Pageable pageable) {
        log.debug("Fetching students with pagination");
        return studentRepository.findAll(pageable);
    }


    /**
     * Get active student by roll number
     */
    public Student getStudentByRollNumber(String rollNumber) {
        log.info("Fetching student with rollNumber={}", rollNumber);
        Student student = studentRepository.findByRollNumber(rollNumber)
                .orElseThrow(() -> new StudentMustBeActiveException("Student not found with roll number: " + rollNumber));
        if (!student.isActive()) {
            throw new StudentMustBeActiveException("Student is not Active with roll number: " + rollNumber);
        }
        return student;
    }

    /**
     * Authenticate student with roll number and email
     */
    public Student login(String rollNumber, String email) {
        log.info("Login attempt for student with rollNumber={}", rollNumber);
        Student student = studentRepository.findByRollNumber(rollNumber)
                .orElseThrow(() -> new StudentMustBeActiveException("Student not found with roll number: " + rollNumber));
        
        if (!student.isActive()) {
            throw new StudentMustBeActiveException("Student is not Active with roll number: " + rollNumber);
        }
        
        if (!student.getEmail().equals(email)) {
            throw new StudentMustBeActiveException("Invalid email for student");
        }
        
        log.info("Student login successful for rollNumber={}", rollNumber);
        return student;
    }

    /**
     * Delete student by roll number
     */
    public void deleteByRollNumber(String rollNumber) {
        log.info("Deleting student with rollNumber={}", rollNumber);

        Student student = studentRepository.findByRollNumber(rollNumber)
                .orElseThrow(() -> new StudentMustBeActiveException("Student not found with roll number: " + rollNumber));
        studentRepository.delete(student);
        log.info("Student deleted successfully with rollNumber={}", rollNumber);
    }
}
