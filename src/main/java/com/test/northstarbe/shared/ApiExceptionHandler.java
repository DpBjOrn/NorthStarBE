package com.test.northstarbe.shared;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
class ApiExceptionHandler {
    record ErrorResponse(String code, String message, String correlationId, Instant timestamp) {}
    @ExceptionHandler(ApiException.class) ResponseEntity<ErrorResponse> api(ApiException e, HttpServletRequest r) { return response(e.status(), e.code(), e.getMessage(), r); }
    @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class}) ResponseEntity<ErrorResponse> validation(Exception e, HttpServletRequest r) {
        String message = e instanceof MethodArgumentNotValidException m ? m.getBindingResult().getFieldErrors().stream().map(x -> x.getField()+" "+x.getDefaultMessage()).collect(Collectors.joining(", ")) : e.getMessage();
        return response(org.springframework.http.HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", message, r);
    }
    @ExceptionHandler(Exception.class) ResponseEntity<ErrorResponse> unknown(Exception e, HttpServletRequest r) {
        e.printStackTrace(); // Temporary diagnostic output; remove after identifying the root cause.
        return response(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Unexpected server error", r);
    }
    private ResponseEntity<ErrorResponse> response(org.springframework.http.HttpStatus s, String c, String m, HttpServletRequest r) { return ResponseEntity.status(s).body(new ErrorResponse(c,m,(String)r.getAttribute(CorrelationIdFilter.ATTRIBUTE),Instant.now())); }
}
