package com.bidforsure.tools.handlers;

import com.bidforsure.tools.exceptions.BadRequestException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.*;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Object> httpMessageNotReadableException(HttpMessageNotReadableException ex) {
        log.error("HttpMessageNotReadableException");
        InvalidFormatException invalidFormatException = (InvalidFormatException) ex.getCause();    // Extract the problematic value
        Object invalidValue = invalidFormatException.getValue();    // Build a meaningful error message
        String errorMessage = String.format("Invalid value for %s', '%s' should be in '%s' type", invalidValue, invalidValue, invalidFormatException.getTargetType().getSimpleName());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "fail");
        body.put("message", errorMessage);
        body.put("errors", ex.getMessage());
        log.error("HttpMessageNotReadableException: {}", ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleValidationExceptions(MethodArgumentNotValidException ex) {
        log.error("MethodArgumentNotValidException");
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        List<String> error = ex.getBindingResult().getFieldErrors().stream().map(DefaultMessageSourceResolvable::getDefaultMessage).toList();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "fail");
        body.put("message", error.get(0));
        body.put("errors", errors);
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Object> illegalArgumentException(IllegalArgumentException ex) {
        log.warn("IllegalArgumentException: {}", ex.getMessage());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "fail");
        body.put("message", ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Object> illegalStateException(IllegalStateException ex) {
        log.warn("IllegalStateException: {}", ex.getMessage());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "fail");
        body.put("message", ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> dataIntegrityViolationException(DataIntegrityViolationException e) {
        log.error("DataIntegrityViolationException: {}", e.getMessage());
        String message = e.getMessage();
        String userMessage;
        if (message != null && message.contains("null value in column")) {
            userMessage = "Required information is missing. Please check your submission.";
        } else if (message != null && message.contains("duplicate key")) {
            userMessage = "This value is already in use. Please choose a different one.";
        } else {
            userMessage = "Unable to save data due to a conflict. Please check your submission.";
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "fail");
        body.put("message", userMessage);
        body.put("errors", message);
        return new ResponseEntity<>(body, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(value = RuntimeException.class)
    public ResponseEntity<Object> runTimeException(RuntimeException ex) {
        log.error("RuntimeException: {}", ex.getMessage());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "fail");
        body.put("message", "Something went wrong");
        body.put("errors", ex.getLocalizedMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .contentType(MediaType.APPLICATION_JSON)
            .body(body);
    }

    @ExceptionHandler(value = Exception.class)
    public ResponseEntity<Object> globalException(Exception ex) {
        log.error("Unhandled exception: {}", ex.getMessage());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "fail");
        body.put("message", "Something went wrong");
        body.put("errors", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .contentType(MediaType.APPLICATION_JSON)
            .body(body);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<?> handleConstraintViolation(ConstraintViolationException ex) {
        List<String> errors = ex.getConstraintViolations()
            .stream()
            .map(v -> v.getMessage())
            .toList();
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> handleAccessDeniedException(AccessDeniedException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "fail");
        response.put("message", "Access Denied");
        return ResponseEntity
            .status(HttpStatus.FORBIDDEN)
            .body(response);
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Object> handleNoSuchElementException(NoSuchElementException exception) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "fail");
        response.put("message", exception.getMessage() != null ? exception.getMessage() : "ITEM NOT FOUND");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Object> handleBadRequestException(BadRequestException exception) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "BAD REQUEST");
        response.put("message", exception.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
}

