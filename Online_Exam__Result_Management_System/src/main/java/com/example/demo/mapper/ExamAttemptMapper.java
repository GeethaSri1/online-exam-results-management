/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 *  This code is proprietary and confidential.
 * Unauthorized copying or distribution is strictly prohibited.
 */
package com.example.demo.mapper;

import com.example.demo.models.Exam;
import com.example.demo.models.ExamAttempt;
import com.example.demo.models.Student;

/**
 * Mapper for ExamAttempt entity
 */
public final class ExamAttemptMapper {

    private ExamAttemptMapper() {}

    /**
     * Create ExamAttempt entity from student and exam
     */
    public static ExamAttempt toEntity(Student student, Exam exam) {
        ExamAttempt attempt = new ExamAttempt();
        attempt.setStudent(student);
        attempt.setExam(exam);
        attempt.setSubmitted(false);
        attempt.setScore(0);
        attempt.setPassed(false);
        return attempt;
    }
}
