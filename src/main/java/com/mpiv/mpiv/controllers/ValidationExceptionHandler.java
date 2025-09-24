package com.mpiv.mpiv.controllers;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class ValidationExceptionHandler {

    private static final Pattern DUPLICATE_KEY_PATTERN = Pattern.compile("Key \\(([^)]+)\\)=\\(([^)]+)\\)");

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", OffsetDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Validation failed");

        Map<String, List<String>> errors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .collect(Collectors.groupingBy(
                fieldError -> fieldError.getField(),
                LinkedHashMap::new,
                Collectors.mapping(DefaultMessageSourceResolvable::getDefaultMessage, Collectors.toList())
            ));

        body.put("errors", errors);
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        HttpStatus status = HttpStatus.CONFLICT;

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", OffsetDateTime.now());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", buildDataIntegrityMessage(ex));

        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleResponseStatusException(
        ResponseStatusException ex,
        HttpServletRequest request
    ) {
        HttpStatusCode statusCode = ex.getStatusCode();
        HttpStatus status = HttpStatus.resolve(statusCode.value());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", OffsetDateTime.now());
        body.put("status", statusCode.value());
        body.put("error", status != null ? status.getReasonPhrase() : "Error");
        body.put("message", buildReasonMessage(ex));

        if (request != null) {
            body.put("path", request.getRequestURI());
        }

        return ResponseEntity.status(statusCode).body(body);
    }

    private String buildReasonMessage(ResponseStatusException ex) {
        String reason = ex.getReason();
        if (reason != null && !reason.isBlank()) {
            return reason;
        }

        String message = ex.getMessage();
        if (message != null && !message.isBlank()) {
            int separatorIndex = message.indexOf(":");
            if (separatorIndex >= 0 && separatorIndex + 1 < message.length()) {
                return message.substring(separatorIndex + 1).trim();
            }
            return message;
        }

        return "Unexpected error";
    }

    private String buildDataIntegrityMessage(DataIntegrityViolationException ex) {
        Throwable rootCause = ex.getMostSpecificCause();
        String rootMessage = rootCause != null ? rootCause.getMessage() : null;

        if (rootMessage != null) {
            Matcher matcher = DUPLICATE_KEY_PATTERN.matcher(rootMessage);
            if (matcher.find()) {
                String column = matcher.group(1);
                String value = matcher.group(2);
                String fieldName = mapColumnToField(column);
                return String.format("Value \"%s\" for field \"%s\" is already in use.", value, fieldName);
            }
        }

        String message = ex.getMessage();
        return message != null ? message : "Data integrity violation.";
    }

    private String mapColumnToField(String column) {
        if ("tax_id".equalsIgnoreCase(column)) {
            return "taxId";
        }
        return toCamelCase(column);
    }

    private String toCamelCase(String value) {
        StringBuilder builder = new StringBuilder();
        boolean upperCaseNext = false;

        for (char current : value.toCharArray()) {
            if (current == '_') {
                upperCaseNext = true;
                continue;
            }

            if (builder.length() == 0) {
                builder.append(Character.toLowerCase(current));
            } else if (upperCaseNext) {
                builder.append(Character.toUpperCase(current));
                upperCaseNext = false;
            } else {
                builder.append(current);
            }
        }

        return builder.toString();
    }
}
