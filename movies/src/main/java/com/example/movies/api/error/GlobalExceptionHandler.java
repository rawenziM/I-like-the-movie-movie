package com.example.movies.api.error;

import com.example.movies.service.exception.MovieServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;
import java.util.stream.Collectors;

/**
 * Global exception handler for REST API.
 * Converts exceptions to standardized ApiError responses.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(MovieServiceException.MovieNotFoundException.class)
    public ResponseEntity<ApiError> handleMovieNotFound(
            MovieServiceException.MovieNotFoundException ex,
            HttpServletRequest request) {
        
        log.warn("Movie not found: {}", ex.getMessage());
        
        ApiError error = ApiError.of(
            "NOT_FOUND",
            ex.getMessage(),
            HttpStatus.NOT_FOUND.value(),
            request.getRequestURI()
        );
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
    
    @ExceptionHandler(MovieServiceException.HBaseOperationException.class)
    public ResponseEntity<ApiError> handleHBaseOperation(
            MovieServiceException.HBaseOperationException ex,
            HttpServletRequest request) {
        
        log.error("HBase operation failed", ex);
        
        ApiError error = ApiError.of(
            "HBASE_ERROR",
            "Database operation failed: " + ex.getMessage(),
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            request.getRequestURI()
        );
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
    
    @ExceptionHandler(MovieServiceException.InvalidRowKeyException.class)
    public ResponseEntity<ApiError> handleInvalidRowKey(
            MovieServiceException.InvalidRowKeyException ex,
            HttpServletRequest request) {
        
        log.warn("Invalid row key: {}", ex.getMessage());
        
        ApiError error = ApiError.of(
            "BAD_REQUEST",
            ex.getMessage(),
            HttpStatus.BAD_REQUEST.value(),
            request.getRequestURI()
        );
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        
        String message = ex.getBindingResult().getFieldErrors().stream()
            .map(FieldError::getDefaultMessage)
            .collect(Collectors.joining(", "));
        
        log.warn("Validation failed: {}", message);
        
        ApiError error = ApiError.of(
            "VALIDATION_ERROR",
            "Validation failed: " + message,
            HttpStatus.BAD_REQUEST.value(),
            request.getRequestURI()
        );
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneral(
            Exception ex,
            HttpServletRequest request) {
        
        log.error("Unexpected error", ex);
        
        ApiError error = ApiError.of(
            "UNEXPECTED",
            "An unexpected error occurred",
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            request.getRequestURI()
        );
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}