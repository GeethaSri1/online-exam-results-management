/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 * This code is proprietary and confidential.
 * Unauthorized copying of this file, via any medium, is strictly prohibited.
 */

package com.example.demo.repositories;


import com.example.demo.models.Questions;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for managing Question entity operations.
 * Provides query methods to fetch questions assigned to a specific exam.
 *
 * @author Chakram
 * @version 1.0
 * @since 2025
 */
@Repository
public interface QuestionsRepository extends MongoRepository<Questions, String> {

    /**
     * Retrieves all questions belonging to the specified exam.
     *
     * @param examId Exam object to filter questions by
     * @return List of related questions
     */
    @Query("{ 'examId' : ?0 }")
    List<Questions> findByExam_Id(String examId);
}
