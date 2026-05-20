/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 * This code is proprietary and confidential.
 * Unauthorized copying of this file, via any medium, is strictly prohibited.
 */

package com.example.demo.repositories;

import com.example.demo.models.Exam;
import com.example.demo.models.ExamAttempt;
import com.example.demo.models.Student;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing ExamAttempt entity database operations.
 * Handles query operations related to students' exam submissions.
 *
 * @author Chakram
 * @version 1.0
 * @since 2025
 */
@Repository
public interface ExamAttemptRepository extends MongoRepository<ExamAttempt, String> {

    /**
     * Finds a student's exam attempt for a specific exam.
     *
     * @param student Student who attempted the exam
     * @param exam The exam attempted by the student
     * @return Optional containing ExamAttempt if exists, else empty
     */
    @Query("{ 'student' : ?0, 'exam' : ?1 }")
    Optional<ExamAttempt> findByStudentAndExam(Student student, Exam exam);

    /**
     * Finds all exam attempts for a specific exam.
     *
     * @param exam The exam to fetch attempts for
     * @return List of ExamAttempt records for the exam
     */
    List<ExamAttempt> findByExam(Exam exam);
}
