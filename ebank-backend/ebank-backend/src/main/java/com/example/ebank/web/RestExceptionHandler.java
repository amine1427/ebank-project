package com.example.ebank.web;

import com.example.ebank.exception.BusinessException;
import com.example.ebank.exception.NotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
public class RestExceptionHandler {

  @ExceptionHandler(NotFoundException.class)
  public ResponseEntity<ApiError> notFound(NotFoundException ex, HttpServletRequest req) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiError.builder()
        .timestamp(Instant.now()).status(404).error("NOT_FOUND").message(ex.getMessage()).path(req.getRequestURI()).build());
  }

  @ExceptionHandler(BusinessException.class)
  public ResponseEntity<ApiError> business(BusinessException ex, HttpServletRequest req) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiError.builder()
        .timestamp(Instant.now()).status(400).error("BUSINESS_ERROR").message(ex.getMessage()).path(req.getRequestURI()).build());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex, HttpServletRequest req) {
    String msg = ex.getBindingResult().getFieldErrors().stream()
        .map(FieldError::getDefaultMessage)
        .collect(Collectors.joining("; "));
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiError.builder()
        .timestamp(Instant.now()).status(400).error("VALIDATION_ERROR").message(msg).path(req.getRequestURI()).build());
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiError> other(Exception ex, HttpServletRequest req) {
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiError.builder()
        .timestamp(Instant.now()).status(500).error("INTERNAL_ERROR").message(ex.getMessage()).path(req.getRequestURI()).build());
  }
}
