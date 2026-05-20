/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 * This code is proprietary and confidential.
 * Unauthorized copying of this file, via any medium, is strictly prohibited.
 */

package com.example.demo.repositories;

import com.example.demo.models.Student;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for managing Student entity operations.
 * Supports finding students by roll number and ID lookup.
 *
 * @author Chakram
 * @version 1.0
 * @since 2025
 */
@Repository
public interface StudentRepository extends MongoRepository<Student, String> {

    /**
     * Finds a student using their unique roll number.
     *
     * @param rollNumber Student's roll number
     * @return Optional containing student if exists, else empty
     */
    @Query("{ 'rollNumber' : ?0 }")
    Optional<Student> findByRollNumber(String rollNumber);

}
