package com.example.movies.service;

import com.example.movies.domain.Movie;
import com.example.movies.Hbase.MovieHBaseRepository;
import com.example.movies.api.dto.MovieDto;
//import com.example.movies.api.dto.MoviePatchDto;
import com.example.movies.api.mapper.MovieMapper;
import com.example.movies.service.exception.MovieServiceException;
import com.example.movies.util.RowKeyGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {
    
    @Mock
    private MovieHBaseRepository repository;
    
    @Mock
    private MovieMapper mapper;
    
    @Mock
    private RowKeyGenerator rowKeyGenerator;
    
    @InjectMocks
    private MovieService movieService;
    
    @Test
    void findByRowKey_Success() throws IOException {
        // Given
        String rowKey = "m#1999#fight_club";
        Movie movie = Movie.builder()
            .rowKey(rowKey)
            .title("Fight Club")
            .year("1999")
            .build();
        MovieDto dto = MovieDto.builder()
            .rowKey(rowKey)
            .title("Fight Club")
            .year("1999")
            .build();
        
        when(repository.findByRowKey(rowKey)).thenReturn(Optional.of(movie));
        when(mapper.toDto(movie)).thenReturn(dto);
        
        // When
        MovieDto result = movieService.findByRowKey(rowKey);
        
        // Then
        assertNotNull(result);
        assertEquals(rowKey, result.getRowKey());
        assertEquals("Fight Club", result.getTitle());
    }
    
    @Test
    void findByRowKey_NotFound() throws IOException {
        // Given
        String rowKey = "nonexistent";
        when(repository.findByRowKey(rowKey)).thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(MovieServiceException.MovieNotFoundException.class,
            () -> movieService.findByRowKey(rowKey));
    }
    
    @Test
    void upsert_GeneratesRowKey() throws IOException {
        // Given
        MovieDto dto = MovieDto.builder()
            .title("Fight Club")
            .year("1999")
            .build();
        
        Movie movie = Movie.builder()
            .rowKey("m#1999#fight_club")
            .title("Fight Club")
            .year("1999")
            .build();
        
        when(rowKeyGenerator.generate("Fight Club", "1999"))
            .thenReturn("m#1999#fight_club");
        when(mapper.toEntity(any(MovieDto.class))).thenReturn(movie);
        
        // When
        MovieDto result = movieService.upsert(dto);
        
        // Then
        assertNotNull(result.getRowKey());
        verify(repository).upsert(movie);
    }
}