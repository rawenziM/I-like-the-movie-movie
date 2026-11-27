package com.example.movies.Hbase;

import com.example.movies.domain.Movie;
import com.example.movies.api.dto.MoviePatchDto;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Movie operations in HBase.
 * Provides CRUD operations and scanning capabilities.
 */
public interface MovieHBaseRepository {
    
    /**
     * Find movie by row key
     * @param rowKey HBase row key
     * @return Optional containing the movie if found
     * @throws IOException if HBase operation fails
     */
    Optional<Movie> findByRowKey(String rowKey) throws IOException;
    
    /**
     * Insert or update movie in HBase
     * @param movie Movie to upsert
     * @throws IOException if HBase operation fails
     */
    void upsert(Movie movie) throws IOException;
    
    /**
     * Partial update of movie fields
     * @param rowKey HBase row key
     * @param patch Partial update data
     * @throws IOException if HBase operation fails
     */
    void patch(String rowKey, MoviePatchDto patch) throws IOException;
    
    /**
     * Delete movie by row key
     * @param rowKey HBase row key
     * @return true if deleted, false if not found
     * @throws IOException if HBase operation fails
     */
    boolean delete(String rowKey) throws IOException;
    
    /**
     * Scan movies with pagination
     * @param startRow Starting row key (exclusive)
     * @param limit Maximum number of results
     * @return List of movies
     * @throws IOException if HBase operation fails
     */
    List<Movie> scan(String startRow, int limit) throws IOException;
}
