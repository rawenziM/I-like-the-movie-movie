package com.example.movies.domain;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Movie domain entity representing a film stored in HBase.
 * Maps to HBase table 'mc:movies' with column family 'd'.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Movie {
    
    /**
     * HBase row key. Format: imdbID or m#<year>#<slug(title)>
     */
    private String rowKey;
    
    /**
     * Movie title
     */
    private String title;
    
    /**
     * Release year (4 digits)
     */
    private String year;
    
    /**
     * Movie rating (G, PG, PG-13, R, etc.)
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
     * Genre(s) comma separated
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
