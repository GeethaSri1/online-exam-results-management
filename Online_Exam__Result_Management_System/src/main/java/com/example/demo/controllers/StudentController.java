/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 *  This code is proprietary and confidential.
 * Unauthorized copying or distribution is strictly prohibited.
 */

package com.example.demo.controllers;

import com.example.demo.dtos.LoginRequestDTO;
import com.example.demo.dtos.LoginResponseDTO;
import com.example.demo.dtos.StudentRequestDTO;
import com.example.demo.dtos.StudentResponseDTO;
import com.example.demo.mapper.StudentMapper;
import com.example.demo.models.Student;
import com.example.demo.security.JwtUtil;
import com.example.demo.services.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for Student APIs
 */
@RestController
@RequestMapping("/students")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
public class StudentController {

    /** Service for student operations */
    private final StudentService studentService;
    
    /** JWT utility for token generation */
    private final JwtUtil jwtUtil;

    /**
     * Register a new student
     */
    @PostMapping
    public ResponseEntity<StudentResponseDTO> addStudent(@Valid @RequestBody StudentRequestDTO dto) {
        log.info("Register student request received | rollNumber={}", dto.getRollNumber());
        StudentResponseDTO response = studentService.registerStudent(dto);
        log.info("Student registered successfully | rollNumber={}", response.getRollNumber());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Student login - generates JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        log.info("Login attempt for student with rollNumber={}", request.getUserId());
        
        // Authenticate student (rollNumber, email)
        Student student = studentService.login(request.getUserId(), request.getPassword());
        
        // Generate JWT token
        String token = jwtUtil.generateToken(student.getRollNumber(), student.getEmail(), "STUDENT");
        
        // Build response
        LoginResponseDTO response = new LoginResponseDTO(
                token,
                student.getRollNumber(),
                student.getEmail(),
                "STUDENT",
                student.getStudentName()
        );
        
        log.info("Student login successful | rollNumber={}", student.getRollNumber());
        return ResponseEntity.ok(response);
    }

    /**
     * Get all students
     */
    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        log.info("Fetch all students request received");
        List<Student> students = studentService.getAllStudents();
        log.info("Fetched {} students successfully", students.size());
        return ResponseEntity.ok(students);
    }

    /**
     * Get students with pagination
     */
    @GetMapping("/paged")
    public ResponseEntity<Page<Student>> getAllStudentsPaged(
            @RequestParam int page,
            @RequestParam int size,
            @RequestParam String sortBy) {
        log.info("Fetch paged students request | page={} | size={} | sortBy={}",
                page,
                size,
                sortBy);
        Page<Student> studentPage = studentService.getAllStudents(
                PageRequest.of(page, size, Sort.by(sortBy)));
        log.info("Paged students fetched | totalElements={} | totalPages={}",
                studentPage.getTotalElements(),
                studentPage.getTotalPages());
        return ResponseEntity.ok(studentPage);
    }

    /**
     * Get student by roll number
     */
    @GetMapping("/{rollNumber}")
    public ResponseEntity<StudentResponseDTO> getStudent(@PathVariable String rollNumber) {
        log.info("Fetch student request received | rollNumber={}", rollNumber);
        Student student = studentService.getStudentByRollNumber(rollNumber);
        StudentResponseDTO response = StudentMapper.toResponse(student);
        log.info("Student fetched successfully | rollNumber={}", rollNumber);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete student by roll number
     */
    @DeleteMapping("/{rollNumber}")
    public ResponseEntity<String> deleteStudent(@PathVariable String rollNumber) {
        log.info("Delete student request received | rollNumber={}", rollNumber);
        studentService.deleteByRollNumber(rollNumber);
        log.info("Student deleted successfully | rollNumber={}", rollNumber);
        return ResponseEntity.ok("Student deleted successfully with roll number: " + rollNumber);
    }
}
