package com.carechoice.backend.identity;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.web.server.ResponseStatusException;

/**
 * Handles API errors and returns safe messages to clients.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(ApiExceptionHandler.class);

    /**
     * Handles expected application errors.
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> handleStatusException(
            ResponseStatusException exception,
            HttpServletRequest request) {

        HttpStatusCode status = exception.getStatusCode();

        String message;

        if (status.value() == 401) {

            // Do not reveal whether the email or password was wrong.
            message = "Email or password is incorrect";

        } else if (status.value() == 409) {

            String reason = exception.getReason();

            /*
             * Preserve the existing duplicate-email response.
             */
            if ("Email address is already registered".equals(reason)) {

                message = "This email is already registered. "
                        + "Use another email or sign in.";

            } else {

                /*
                 * Other conflicts use their own messages.
                 *
                 * Example:
                 * Working hours overlap an existing schedule.
                 */
                message = reason != null
                        ? reason
                        : "The request conflicts with an existing record.";
            }

        } else if (status.value() == 400) {

            message = exception.getReason() != null
                    ? exception.getReason()
                    : "Please check the information you entered.";

        } else {

            message = "The request could not be completed.";
        }

        return createResponse(status, message, request);
    }

    /**
     * Handles invalid request fields.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationException(
            MethodArgumentNotValidException exception,
            HttpServletRequest request) {

        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse("Please check the information you entered.");

        return createResponse(
                HttpStatus.BAD_REQUEST,
                message,
                request
        );
    }

    /**
     * Handles malformed JSON.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleInvalidJson(
            HttpMessageNotReadableException exception,
            HttpServletRequest request) {

        return createResponse(
                HttpStatus.BAD_REQUEST,
                "Please provide a valid JSON request.",
                request
        );
    }

    /**
     * Handles unexpected application errors.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpectedException(
            Exception exception,
            HttpServletRequest request) {

        // Keep technical details in backend logs.
        logger.error(
                "Unexpected error processing {} {}",
                request.getMethod(),
                request.getRequestURI(),
                exception
        );

        return createResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Something went wrong. Please try again.",
                request
        );
    }

    /**
     * Creates a consistent JSON error response.
     */
    private ResponseEntity<ApiError> createResponse(
            HttpStatusCode status,
            String message,
            HttpServletRequest request) {

        HttpStatus knownStatus =
                HttpStatus.resolve(status.value());

        String error = knownStatus != null
                ? knownStatus.getReasonPhrase()
                : "HTTP Error";

        ApiError response = new ApiError(
                status.value(),
                error,
                message,
                request.getRequestURI()
        );

        return ResponseEntity
                .status(status)
                .body(response);
    }

    /**
     * Public API error structure.
     */
    public record ApiError(
            int status,
            String error,
            String message,
            String path
    ) {
    }
}
