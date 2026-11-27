package com.example.movies.api.error;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Standardized API error response model.
 * Provides consistent error format across all endpoints.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiError {
    
    /**
     * Error code for client identification
     */
    private String code;
    
    /**
     * Human-readable error message
     */
    private String message;
    
    /**
     * HTTP status code
     */
    private int status;
    
    /**
     * Request path that caused the error
     */
    private String path;
    
    /**
     * Timestamp of the error
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;
    
    public static ApiError of(String code, String message, int status, String path) {
        return ApiError.builder()
            .code(code)
            .message(message)
            .status(status)
            .path(path)
            .timestamp(LocalDateTime.now())
            .build();
    }
}