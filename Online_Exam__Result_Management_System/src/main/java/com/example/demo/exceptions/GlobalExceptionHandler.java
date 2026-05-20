/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 * This code is proprietary and confidential.
 * Unauthorized copying or distribution is strictly prohibited.
 */

package com.example.demo.exceptions;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for the application.
 *
 * <p>
 * This class intercepts all custom and runtime exceptions thrown
 * from controllers and returns a standardized error response.
 * </p>
 *
 * <p>
 * It also logs exception details for monitoring and debugging purposes.
 * </p>
 *
 * @author Chakram
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Builds a standardized error response body.
     *
     * @param error   exception name or error identifier
     * @param message detailed error message
     * @param status  HTTP status to be returned
     * @return {@link ResponseEntity} containing error details
     */
    private ResponseEntity<Map<String, Object>> buildErrorResponse(String error, String message, HttpStatus status) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("error", error);
        response.put("message", message);
        return new ResponseEntity<>(response, status);
    }

    /**
     * Handles late exam registration attempts.
     *
     * @param ex thrown {@link NoLateRegistrationException}
     * @return error response with HTTP 404 status
     */
    @ExceptionHandler(NoLateRegistrationException.class)
    public ResponseEntity<Map<String, Object>> handleNoLateRegistration(NoLateRegistrationException ex) {
        log.warn("Late exam registration attempt blocked: {}", ex.getMessage());
        return buildErrorResponse(
                "NoLateRegistrationException",
                "No Late Registrations are Accepted",
                HttpStatus.NOT_FOUND);
    }

    /**
     * Handles multiple exam attempt submissions.
     *
     * @param ex thrown {@link NoMultipleAttemptsException}
     * @return error response with HTTP 404 status
     */
    @ExceptionHandler(NoMultipleAttemptsException.class)
    public ResponseEntity<Map<String, Object>> handleMultipleAttempts(NoMultipleAttemptsException ex) {
        log.warn("Multiple exam submission blocked: {}", ex.getMessage());
        return buildErrorResponse(
                "NoMultipleAttemptsException",
                ex.getMessage(),
                HttpStatus.NOT_FOUND);
    }

    /**
     * Handles access to inactive exams.
     *
     * @param ex thrown {@link ExamMustBeActiveException}
     * @return error response with HTTP 404 status
     */
    @ExceptionHandler(ExamMustBeActiveException.class)
    public ResponseEntity<Map<String, Object>> handleInactiveExam(ExamMustBeActiveException ex) {
        log.warn("Inactive exam access blocked: {}", ex.getMessage());
        return buildErrorResponse(
                "ExamMustBeActiveException",
                ex.getMessage(),
                HttpStatus.NOT_FOUND);
    }

    /**
     * Handles duplicate data scenarios.
     *
     * @param ex thrown {@link DuplicateException}
     * @return error response with HTTP 404 status
     */
    @ExceptionHandler(DuplicateException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicate(DuplicateException ex) {
        log.warn("Duplicate data detected: {}", ex.getMessage());
        return buildErrorResponse(
                "DuplicateException",
                ex.getMessage(),
                HttpStatus.NOT_FOUND);
    }

    /**
     * Handles inactive or invalid student access.
     *
     * @param ex thrown {@link StudentMustBeActiveException}
     * @return error response with HTTP 404 status
     */
    @ExceptionHandler(StudentMustBeActiveException.class)
    public ResponseEntity<Map<String, Object>> handleInactiveStudent(StudentMustBeActiveException ex) {
        log.warn("Inactive or invalid student access: {}", ex.getMessage());
        return buildErrorResponse(
                "StudentMustBeActiveException",
                ex.getMessage(),
                HttpStatus.NOT_FOUND);
    }

    /**
     * Handles invalid exam date errors.
     *
     * @param ex thrown {@link InvalidExamDateException}
     * @return error response with HTTP 404 status
     */
    @ExceptionHandler(InvalidExamDateException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidExamDate(InvalidExamDateException ex) {
        log.warn("Invalid exam date detected: {}", ex.getMessage());
        return buildErrorResponse(
                "InvalidExamDateException",
                ex.getMessage(),
                HttpStatus.NOT_FOUND);
    }

    /**
     * Handles exam attempt not found scenarios.
     *
     * @param ex thrown {@link AttemptNotFoundException}
     * @return error response with HTTP 404 status
     */
    @ExceptionHandler(AttemptNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleAttemptNotFound(AttemptNotFoundException ex) {
        log.warn("Exam attempt not found: {}", ex.getMessage());
        return buildErrorResponse(
                "AttemptNotFoundException",
                ex.getMessage(),
                HttpStatus.NOT_FOUND);
    }

    /**
     * Handles cases where an exam has already been submitted.
     *
     * @param ex thrown {@link ExamAlreadySubmittedException}
     * @return error response with HTTP 400 status
     */
    @ExceptionHandler(ExamAlreadySubmittedException.class)
    public ResponseEntity<Map<String, Object>> handleExamAlreadySubmitted(ExamAlreadySubmittedException ex) {
        log.warn("Exam already submitted: {}", ex.getMessage());
        return buildErrorResponse(
                "ExamAlreadySubmittedException",
                ex.getMessage(),
                HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles unauthorized access attempts.
     *
     * @param ex thrown {@link UnauthorizedException}
     * @return error response with HTTP 400 status
     */
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<Map<String, Object>> handleUnauthorizedException(UnauthorizedException ex) {
        log.warn("Unauthorized access attempt: {}", ex.getMessage());
        return buildErrorResponse(
                "Unauthorized Details",
                ex.getMessage(),
                HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles cases where teacher details are not found.
     *
     * @param ex thrown {@link TeacherNotFoundException}
     * @return error response with HTTP 400 status
     */
    @ExceptionHandler(TeacherNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleTeacherNotFoundException(TeacherNotFoundException ex) {
        log.warn("Teacher not found: {}", ex.getMessage());
        return buildErrorResponse(
                "Teacher Details Not Found",
                ex.getMessage(),
                HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles unsupported operations.
     *
     * @param ex thrown {@link UnsupportedOperationException}
     * @return error response with HTTP 500 status
     */
    @ExceptionHandler(UnsupportedOperationException.class)
    public ResponseEntity<Map<String, Object>> handleUnsupportedOperation(UnsupportedOperationException ex) {
        log.error("Unsupported operation encountered: {}", ex.getMessage(), ex);
        Map<String, Object> response = new HashMap<>();
        response.put("error", "UnsupportedOperationException");
        response.put("message", ex.getMessage());
        response.put("timestamp", LocalDateTime.now());
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Handles JWT token validation errors (expired, invalid, etc.).
     *
     * @param ex thrown exception during JWT validation
     * @return error response with HTTP 401 status
     */
    @ExceptionHandler(io.jsonwebtoken.JwtException.class)
    public ResponseEntity<Map<String, Object>> handleJwtException(io.jsonwebtoken.JwtException ex) {
        log.warn("JWT validation error: {}", ex.getMessage());
        return buildErrorResponse(
                "Invalid JWT Token",
                "Token is invalid or expired. Please login again.",
                HttpStatus.UNAUTHORIZED);
    }

    /**
     * Handles access denied errors (403 - insufficient permissions).
     *
     * @param ex thrown {@link AccessDeniedException}
     * @return error response with HTTP 403 status
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex) {
        log.warn("Access denied: {}", ex.getMessage());
        return buildErrorResponse(
                "Access Denied",
                "You do not have permission to access this resource.",
                HttpStatus.FORBIDDEN);
    }
}
