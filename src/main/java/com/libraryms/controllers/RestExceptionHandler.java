package com.libraryms.controllers;

import com.libraryms.exceptions.NotFoundException;
import com.fasterxml.jackson.core.JsonParseException;
import io.jsonwebtoken.JwtException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(NotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler({IllegalStateException.class, DataIntegrityViolationException.class})
    public ResponseEntity<Map<String, Object>> handleBadRequest(Exception ex) {
        return error(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadableJson(HttpMessageNotReadableException ex) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("error", "Invalid JSON request body");
        payload.put("details", jsonParseHint(ex));
        return ResponseEntity.badRequest().body(payload);
    }

    @ExceptionHandler({MethodArgumentNotValidException.class})
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("error", "Validation failed");
        payload.put("details", ex.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> Map.of(
                        "field", fieldError.getField(),
                        "message", fieldError.getDefaultMessage()))
                .toList());
        return ResponseEntity.badRequest().body(payload);
    }

    @ExceptionHandler({AuthenticationException.class, JwtException.class})
    public ResponseEntity<Map<String, Object>> handleUnauthorized(Exception ex) {
        return error(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleForbidden(AccessDeniedException ex) {
        return error(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    private String jsonParseHint(HttpMessageNotReadableException ex) {
        Throwable cause = ex.getMostSpecificCause();
        if (cause instanceof JsonParseException jsonParseException) {
            String message = jsonParseException.getOriginalMessage();
            if (message != null && (message.contains("CTRL-CHAR") || message.contains("code 10"))) {
                return "JSON strings cannot contain unescaped line breaks. "
                        + "Paste tokens, passwords, and OTP values on a single line with no extra spaces or newlines.";
            }
            return message == null ? "Malformed JSON payload" : message;
        }
        return ex.getMessage() == null ? "Malformed JSON payload" : ex.getMessage();
    }

    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(Map.of("error", message == null ? status.getReasonPhrase() : message));
    }
}

