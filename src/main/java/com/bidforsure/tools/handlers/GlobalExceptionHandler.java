package com.bidforsure.tools.handlers;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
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

    @ExceptionHandler(value = DataIntegrityViolationException.class)
    public ResponseEntity<Object> dataIntegrityViolationException(DataIntegrityViolationException e) {
        log.error("DataIntegrityViolationException: {}", e.getMessage());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "fail");
        if (e.getMessage().contains("Duplicate entry")) {
            int start = e.getMessage().indexOf("Duplicate entry");
            int end = e.getMessage().indexOf("' for key");
            body.put("message", e.getMessage().substring(start + 17, end) + " already existed");
        } else if (e.getMessage().contains("Cannot add or update")) {
            body.put("message", "Data not found with selected field");
        } else body.put("message", "Cannot delete, Data assign to someone");
        body.put("errors", e.getMessage());
        return new ResponseEntity<>(body, HttpStatus.CONFLICT);
    }


    @ExceptionHandler(value = RuntimeException.class)
    public ResponseEntity<Object> runTimeException(RuntimeException ex) {
        log.error("RuntimeException: {}", ex.getMessage());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "fail");
        body.put("message", "Something went wrong");
        body.put("errors", ex.getLocalizedMessage());
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(value = Exception.class)
    public ResponseEntity<Object> globalException(Exception ex) {
        log.error("Unhandled exception: {}", ex.getMessage());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "fail");
        body.put("message", "Something went wrong");
        body.put("errors", ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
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
        response.put("message", "ITEM NOT FOUND");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }
}

