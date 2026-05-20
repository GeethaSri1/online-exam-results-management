/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 *  This code is proprietary and confidential.
 * Unauthorized copying or distribution is strictly prohibited.
 */

package com.example.demo.mapper;

import com.example.demo.dtos.ExamRequestDTO;
import com.example.demo.models.Exam;

/**
 * Mapper for Exam entity
 */
public final class ExamMapper {

    private ExamMapper() {}

    /**
     * Convert ExamRequestDTO to Exam entity
     */
    public static Exam toEntity(ExamRequestDTO dto) {
        Exam exam = new Exam();
        exam.setSubjectName(dto.getSubjectName());
        exam.setDateOfExam(dto.getDateOfExam());
        exam.setExamDuration(dto.getExamDuration());
        exam.setNoOfQuestions(dto.getNoOfQuestions());
        exam.setCutoffMarks(dto.getCutoffMarks());
        exam.setIsActive(dto.getIsActive());
        return exam;
    }
}
