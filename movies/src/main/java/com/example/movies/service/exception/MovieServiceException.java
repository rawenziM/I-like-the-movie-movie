package com.example.movies.service.exception;

/**
 * Base exception for movie service operations.
 * Wraps lower-level exceptions into domain-specific errors.
 */
public class MovieServiceException extends RuntimeException {
    
    public MovieServiceException(String message) {
        super(message);
    }
    
    public MovieServiceException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public static class MovieNotFoundException extends MovieServiceException {
        public MovieNotFoundException(String rowKey) {
            super("Movie not found with rowKey: " + rowKey);
        }
    }
    
    public static class HBaseOperationException extends MovieServiceException {
        public HBaseOperationException(String operation, Throwable cause) {
            super("HBase operation failed: " + operation, cause);
        }
    }
    
    public static class InvalidRowKeyException extends MovieServiceException {
        public InvalidRowKeyException(String rowKey) {
            super("Invalid row key format: " + rowKey);
        }
    }
}