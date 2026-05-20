/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 *  This code is proprietary and confidential.
 * Unauthorized copying or distribution is strictly prohibited.
 */
package com.example.demo.mapper;

import com.example.demo.dtos.StudentRequestDTO;
import com.example.demo.dtos.StudentResponseDTO;
import com.example.demo.models.Student;


/**
 * Mapper for Student entity
 */
public final class StudentMapper {

    /** Prevent instantiation */
    private StudentMapper() {}

    /**
     * Convert StudentRequestDTO to Student entity
     */
    public static Student toEntity(StudentRequestDTO dto) {
        Student student = new Student();
        student.setRollNumber(dto.getRollNumber());
        student.setStudentName(dto.getStudentName());
        student.setEmail(dto.getEmail());
        student.setYearOfStudy(dto.getYearOfStudy());
        student.setActive(true);
        return student;
    }


    /**
     * Convert Student entity to StudentResponseDTO
     */
    public static StudentResponseDTO toResponse(Student student) {
        StudentResponseDTO dto = new StudentResponseDTO();
        dto.setId(student.getId());
        dto.setRollNumber(student.getRollNumber());
        dto.setStudentName(student.getStudentName());
        dto.setEmail(student.getEmail());
        dto.setYearOfStudy(student.getYearOfStudy());
        dto.setIsActive(student.isActive());
        return dto;
    }
}
