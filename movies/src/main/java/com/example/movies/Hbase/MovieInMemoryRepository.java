package com.example.movies.Hbase;

import com.example.movies.domain.Movie;
import com.example.movies.api.dto.MoviePatchDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

/**
 * In-memory implementation of MovieHBaseRepository.
 * Used when HBase is disabled for development/testing.
 */
@Slf4j
@Repository
@ConditionalOnProperty(prefix = "hbase", name = "enabled", havingValue = "false", matchIfMissing = true)
public class MovieInMemoryRepository implements MovieHBaseRepository {
    
    private final ConcurrentMap<String, Movie> storage = new ConcurrentHashMap<>();
    
    @Override
    public Optional<Movie> findByRowKey(String rowKey) throws IOException {
        Movie movie = storage.get(rowKey);
        log.debug("Found movie in memory: {}", rowKey);
        return Optional.ofNullable(movie);
    }
    
    @Override
    public void upsert(Movie movie) throws IOException {
        storage.put(movie.getRowKey(), movie);
        log.info("Upserted movie in memory: {}", movie.getRowKey());
    }
    
    @Override
    public void patch(String rowKey, MoviePatchDto patch) throws IOException {
        Movie existing = storage.get(rowKey);
        if (existing == null) {
            throw new IOException("Movie not found for patch: " + rowKey);
        }
        
        Movie updated = Movie.builder()
            .rowKey(existing.getRowKey())
            .title(patch.getTitle() != null ? patch.getTitle() : existing.getTitle())
            .year(patch.getYear() != null ? patch.getYear() : existing.getYear())
            .rated(patch.getRated() != null ? patch.getRated() : existing.getRated())
            .released(patch.getReleased() != null ? patch.getReleased() : existing.getReleased())
            .runtime(patch.getRuntime() != null ? patch.getRuntime() : existing.getRuntime())
            .genre(patch.getGenre() != null ? patch.getGenre() : existing.getGenre())
            .director(patch.getDirector() != null ? patch.getDirector() : existing.getDirector())
            .writer(patch.getWriter() != null ? patch.getWriter() : existing.getWriter())
            .actors(patch.getActors() != null ? patch.getActors() : existing.getActors())
            .build();
        
        storage.put(rowKey, updated);
        log.info("Patched movie in memory: {}", rowKey);
    }
    
    @Override
    public boolean delete(String rowKey) throws IOException {
        Movie removed = storage.remove(rowKey);
        boolean deleted = removed != null;
        log.info("Deleted movie from memory: {} (existed: {})", rowKey, deleted);
        return deleted;
    }
    
    @Override
    public List<Movie> scan(String startRowInclusive, int limit) throws IOException {
        List<Movie> result = storage.keySet().stream()
            .sorted()
            .filter(key -> startRowInclusive == null || key.compareTo(startRowInclusive) >= 0)
            .limit(limit)
            .map(storage::get)
            .collect(Collectors.toList());
        
        log.debug("Scanned {} movies from memory starting at: {}", result.size(), startRowInclusive);
        return result;
    }
}