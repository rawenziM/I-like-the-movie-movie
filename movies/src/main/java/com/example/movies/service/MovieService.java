package com.example.movies.service;

import com.example.movies.domain.Movie;
import com.example.movies.Hbase.MovieHBaseRepository;
import com.example.movies.api.dto.MovieDto;
import com.example.movies.api.dto.MoviePatchDto;
import com.example.movies.api.mapper.MovieMapper;
import com.example.movies.service.exception.MovieServiceException;
import com.example.movies.util.RowKeyGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.List;

/**
 * Service layer for movie operations.
 * Handles business logic and exception translation.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MovieService {
    
    private final MovieHBaseRepository repository;
    private final MovieMapper mapper;
    private final RowKeyGenerator rowKeyGenerator;
    
    /**
     * Find movie by row key
     */
    public MovieDto findByRowKey(String rowKey) {
        try {
            return repository.findByRowKey(rowKey)
                .map(mapper::toDto)
                .orElseThrow(() -> new MovieServiceException.MovieNotFoundException(rowKey));
        } catch (IOException e) {
            throw new MovieServiceException.HBaseOperationException("findByRowKey", e);
        }
    }
    
    /**
     * Upsert movie (insert or update)
     */
    public MovieDto upsert(MovieDto movieDto) {
        try {
            // Generate row key if not provided
            if (!StringUtils.hasText(movieDto.getRowKey())) {
                String generatedKey = rowKeyGenerator.generate(movieDto.getTitle(), movieDto.getYear());
                movieDto.setRowKey(generatedKey);
            }
            
            Movie movie = mapper.toEntity(movieDto);
            repository.upsert(movie);
            
            log.info("Upserted movie: {}", movie.getRowKey());
            return movieDto;
        } catch (IOException e) {
            throw new MovieServiceException.HBaseOperationException("upsert", e);
        }
    }
    
    /**
     * Partial update of movie
     */
    public void patch(String rowKey, MoviePatchDto patchDto) {
        try {
            // Verify movie exists
            if (repository.findByRowKey(rowKey).isEmpty()) {
                throw new MovieServiceException.MovieNotFoundException(rowKey);
            }
            
            repository.patch(rowKey, patchDto);
            log.info("Patched movie: {}", rowKey);
        } catch (IOException e) {
            throw new MovieServiceException.HBaseOperationException("patch", e);
        }
    }
    
    /**
     * Delete movie by row key
     */
    public void delete(String rowKey) {
        try {
            boolean deleted = repository.delete(rowKey);
            if (!deleted) {
                throw new MovieServiceException.MovieNotFoundException(rowKey);
            }
            log.info("Deleted movie: {}", rowKey);
        } catch (IOException e) {
            throw new MovieServiceException.HBaseOperationException("delete", e);
        }
    }
    
    /**
     * Scan movies with pagination
     */
    public List<MovieDto> scan(String startRow, int limit) {
        try {
            // Validate limit
            if (limit <= 0 || limit > 1000) {
                limit = 50; // Default safe limit
            }
            
            List<Movie> movies = repository.scan(startRow, limit);
            return mapper.toDtoList(movies);
        } catch (IOException e) {
            throw new MovieServiceException.HBaseOperationException("scan", e);
        }
    }
}