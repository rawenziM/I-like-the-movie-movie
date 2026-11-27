package com.example.movies.api.mapper;

import com.example.movies.domain.Movie;
import com.example.movies.api.dto.MovieDto;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

//import java.util.ArrayList;
import java.util.List;

/**
 * MapStruct mapper for Movie entity and DTO conversions.
 * Handles automatic mapping between domain and API layers.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MovieMapper {
    
    /**
     * Convert Movie entity to DTO
     */
    MovieDto toDto(Movie movie);
    
    /**
     * Convert MovieDto to entity
     */
    Movie toEntity(MovieDto movieDto);
    
    /**
     * Convert list of entities to DTOs
     */
    List<MovieDto> toDtoList(List<Movie> movies);
    
    /**
     * Convert list of DTOs to entities
     */
    List<Movie> toEntityList(List<MovieDto> movieDtos);
}