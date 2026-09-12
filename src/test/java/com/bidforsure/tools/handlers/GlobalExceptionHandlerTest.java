package com.bidforsure.tools.handlers;

import com.bidforsure.tools.exceptions.BadRequestException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void missingQuoteIsHttp404() {
        ResponseEntity<Object> response = handler.handleNoSuchElementException(
            new NoSuchElementException("Quote not found: 9"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals("Quote not found: 9", body.get("message"));
    }

    @Test
    void invalidQuoteTransitionIsHttp400() {
        ResponseEntity<Object> response = handler.handleBadRequestException(
            new BadRequestException("Cannot reject an already accepted quote"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals("Cannot reject an already accepted quote", body.get("message"));
    }
}
