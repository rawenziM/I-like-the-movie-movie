package com.example.movies.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Movie DTO for REST API operations.
 * Includes validation annotations for request validation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovieDto {
    
    /**
     * HBase row key. Required for updates, optional for creates.
     */
    private String rowKey;
    
    /**
     * Movie title (required)
     */
    @NotBlank(message = "Title is required")
    private String title;
    
    /**
     * Release year (must be 4 digits)
     */
    @Pattern(regexp = "\\d{4}", message = "Year must be 4 digits")
    private String year;
    
    /**
     * Movie rating
     */
    private String rated;
    
    /**
     * Release date
     */
    private String released;
    
    /**
     * Runtime in minutes
     */
    private String runtime;
    
    /**
     * Genre(s)
     */
    private String genre;
    
    /**
     * Director name(s)
     */
    private String director;
    
    /**
     * Writer name(s)
     */
    private String writer;
    
    /**
     * Actor name(s)
     */
    private String actors;
}