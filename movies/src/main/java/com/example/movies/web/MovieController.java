package com.example.movies.web;

import com.example.movies.api.dto.MovieDto;
import com.example.movies.api.dto.MoviePatchDto;
import com.example.movies.service.MovieService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;

/**
 * REST Controller for movie operations.
 * Provides CRUD endpoints with proper HTTP semantics.
 */
@Slf4j
@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
@Validated
public class MovieController {
    
    private final MovieService movieService;
    
    /**
     * Get movie by row key
     * GET /api/movies/{rowKey}
     * Note: URL encoding required for # characters (%23)
     */
    @GetMapping("/{rowKey}")
    public ResponseEntity<MovieDto> getMovie(@PathVariable String rowKey) {
        log.debug("Getting movie with rowKey: {}", rowKey);
        MovieDto movie = movieService.findByRowKey(rowKey);
        return ResponseEntity.ok(movie);
    }
    
    /**
     * Scan movies with pagination
     * GET /api/movies?startRow=m%231999%23&limit=50
     */
    @GetMapping
    public ResponseEntity<List<MovieDto>> scanMovies(
            @RequestParam(required = false) String startRow,
            @RequestParam(defaultValue = "50") @Min(1) @Max(1000) int limit) {
        
        log.debug("Scanning movies from: {}, limit: {}", startRow, limit);
        List<MovieDto> movies = movieService.scan(startRow, limit);
        return ResponseEntity.ok(movies);
    }
    
    /**
     * Create or update movie
     * POST /api/movies
     */
    @PostMapping
    public ResponseEntity<MovieDto> upsertMovie(@Valid @RequestBody MovieDto movieDto) {
        log.debug("Upserting movie: {}", movieDto.getTitle());
        MovieDto result = movieService.upsert(movieDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }
    
    /**
     * Partially update movie
     * PATCH /api/movies/{rowKey}
     * Note: # characters in rowKey must be URL-encoded as %23
     */
    @PatchMapping("/{rowKey}")
    public ResponseEntity<Void> patchMovie(
            @PathVariable String rowKey,
            @Valid @RequestBody MoviePatchDto patchDto) {
        
        log.debug("Patching movie with rowKey: {}", rowKey);
        movieService.patch(rowKey, patchDto);
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Delete movie
     * DELETE /api/movies/{rowKey}
     */
    @DeleteMapping("/{rowKey}")
    public ResponseEntity<Void> deleteMovie(@PathVariable String rowKey) {
        log.debug("Deleting movie with rowKey: {}", rowKey);
        movieService.delete(rowKey);
        return ResponseEntity.noContent().build();
    }
}