package com.lablinkpro.lablink.api;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiErrorResponse> handle(ResponseStatusException ex, HttpServletRequest request) {
        int status = ex.getStatusCode().value();

        String error = ex.getStatusCode().toString(); // ex.: "404 NOT_FOUND"
        String message = ex.getReason() != null ? ex.getReason() : "Request failed";

        return ResponseEntity.status(status)
                .body(ApiErrorResponse.of(status, error, message, request.getRequestURI()));
    }
}
