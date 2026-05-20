package com.example.demo.repositories;

import com.example.demo.models.Teacher;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Teacher entity CRUD operations.
 * Allows searching exams by ID and subject name.
 *
 * @author Chakram
 * @version 1.0
 * @since 2025
 */
@Repository
public interface TeacherRepository extends MongoRepository<Teacher, String> {

    /**
     * Retrieves a teacher by their unique teacher ID.
     *
     * <p>
     * This method is commonly used for authentication
     * and validation purposes.
     * </p>
     *
     * @param teacherId unique identifier of the teacher
     * @return {@link Optional} containing {@link Teacher} if found,
     *         or empty if no matching record exists
     */
    @Query("{ 'teacherId' : ?0 }")
    Optional<Teacher> findByTeacherId(String teacherId);
}
