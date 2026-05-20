/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 * This code is proprietary and confidential.
 * Unauthorized copying of this file, via any medium, is strictly prohibited.
 */

package com.example.demo.repositories;

import com.example.demo.models.Exam;
import org.springframework.data.domain.Page;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * Repository interface for Exam entity CRUD operations.
 * Allows searching exams by ID and subject name.
 *
 * @author Chakram
 * @version 1.0
 * @since 2025
 */
@Repository
public interface ExamRepository extends MongoRepository<Exam, String> {


    /**
     * Searches for an exam using its subject name.
     *
     * @param subjectName Name of the subject
     * @return Optional containing the exam if exists
     */
    @Query("{ 'subjectName' : ?0 }")
    Optional<Exam> findExamBySubjectName(String subjectName);


    Page<Exam> findBySubjectNameContainingIgnoreCase(String subjectName, Pageable pageable);
}

