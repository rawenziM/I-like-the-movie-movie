package com.example.movies.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Pattern;

/**
 * DTO for partial movie updates.
 * All fields are optional for PATCH operations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MoviePatchDto {
    
    private String title;
    
    @Pattern(regexp = "\\d{4}", message = "Year must be 4 digits")
    private String year;
    
    private String rated;
    private String released;
    private String runtime;
    private String genre;
    private String director;
    private String writer;
    private String actors;
}