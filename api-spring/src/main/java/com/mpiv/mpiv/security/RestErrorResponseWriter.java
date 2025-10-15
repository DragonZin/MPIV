package com.mpiv.mpiv.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletResponse;

final class RestErrorResponseWriter {

    private RestErrorResponseWriter() {
    }

    static void write(HttpServletResponse response,
                      ObjectMapper objectMapper,
                      HttpStatus status,
                      String message,
                      String path) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        RestErrorResponse payload = new RestErrorResponse(status.value(), message, path);
        objectMapper.writeValue(response.getWriter(), payload);
    }
}
