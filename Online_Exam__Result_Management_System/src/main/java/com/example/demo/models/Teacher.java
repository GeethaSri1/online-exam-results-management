package com.example.demo.models;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Represents a Teacher entity stored in the MongoDB database.
 *
 * <p>
 * This model holds authentication and profile information
 * related to teachers who can create exams and manage questions.
 * </p>
 *
 * <p>
 * MongoDB Collection: <b>teachers</b>
 * </p>
 *
 * @author Chakram
 */
@Document(collection = "teachers")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Teacher {

    /**
     * Unique MongoDB identifier.
     */
    @Id
    private String id;

    /**
     * Unique teacher identifier used for login.
     *
     * <p>
     * Indexed and enforced as unique in the database.
     * </p>
     */
    @Indexed(unique = true)
    @NotBlank(message = "Teacher Id is required")
    private String teacherId;

    /**
     * Full name of the teacher.
     */
    @NotBlank(message = "Teacher name is required")
    private String name;

    /**
     * Password used for teacher authentication.
     */
    @NotBlank(message = "Password is required")
    private String password;

    /**
     * Indicates whether the teacher account is active.
     *
     * <p>
     * Used to enable or disable access without deleting the record.
     * </p>
     */
    private boolean active;

    private boolean isDeleted;
}
