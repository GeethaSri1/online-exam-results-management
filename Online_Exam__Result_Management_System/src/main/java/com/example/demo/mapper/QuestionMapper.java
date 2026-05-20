/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 *  This code is proprietary and confidential.
 * Unauthorized copying or distribution is strictly prohibited.
 */
package com.example.demo.mapper;

import com.example.demo.dtos.QuestionRequestDTO;
import com.example.demo.models.Exam;
import com.example.demo.models.Questions;

/**
 * Mapper for Question entity
 */
public final class QuestionMapper {

    /** Prevent instantiation */
    private QuestionMapper() {}

    /**
     * Convert QuestionRequestDTO to Question entity
     */
    public static Questions toEntity(QuestionRequestDTO dto, Exam exam) {
        Questions q = new Questions();
        q.setExam(exam);
        q.setQuestionText(dto.getQuestionText());
        q.setOptionA(dto.getOptionA());
        q.setOptionB(dto.getOptionB());
        q.setOptionC(dto.getOptionC());
        q.setOptionD(dto.getOptionD());
        q.setCorrectAnswer(dto.getCorrectAnswer());
        return q;
    }
}
