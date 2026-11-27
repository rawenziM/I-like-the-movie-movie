package com.example.movies.web;

import com.example.movies.api.dto.MovieDto;
import com.example.movies.config.JwtService;
import com.example.movies.repo.UserRepo;
import com.example.movies.service.MovieService;
import com.example.movies.service.exception.MovieServiceException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;


import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovieController.class)
@AutoConfigureMockMvc(addFilters = false)
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private UserRepo userRepo;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getMovie_Success() throws Exception {
        // Given
        String rowKey = "m#1999#fight_club";
        MovieDto movie = MovieDto.builder()
            .rowKey(rowKey)
            .title("Fight Club")
            .year("1999")
            .build();

        when(movieService.findByRowKey(rowKey)).thenReturn(movie);

        // When & Then
        mockMvc.perform(get("/api/movies/{rowKey}", rowKey))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.rowKey").value(rowKey))
            .andExpect(jsonPath("$.title").value("Fight Club"));
    }

    @Test
    void getMovie_NotFound() throws Exception {
        // Given
        String rowKey = "nonexistent";
        when(movieService.findByRowKey(rowKey))
            .thenThrow(new MovieServiceException.MovieNotFoundException(rowKey));

        // When & Then
        mockMvc.perform(get("/api/movies/{rowKey}", rowKey))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void upsertMovie_Success() throws Exception {
        // Given
        MovieDto input = MovieDto.builder()
            .title("Fight Club")
            .year("1999")
            .build();

        MovieDto output = MovieDto.builder()
            .rowKey("m#1999#fight_club")
            .title("Fight Club")
            .year("1999")
            .build();

        when(movieService.upsert(any(MovieDto.class))).thenReturn(output);

        // When & Then
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(input)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.rowKey").value("m#1999#fight_club"));
    }

    @Test
    void upsertMovie_ValidationError() throws Exception {
        // Given
        MovieDto invalid = MovieDto.builder()
            .year("99") // Invalid year format
            .build();

        // When & Then
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalid)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void deleteMovie_Success() throws Exception {
        // Given
        String rowKey = "m#1999#fight_club";
        doNothing().when(movieService).delete(rowKey);

        // When & Then
        mockMvc.perform(delete("/api/movies/{rowKey}", rowKey))
            .andExpect(status().isNoContent());
    }
}