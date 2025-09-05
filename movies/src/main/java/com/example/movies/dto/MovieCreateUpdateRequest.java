package com.example.movies.dto;
import com.example.movies.domain.MovieType;
import jakarta.validation.constraints.*;
public record MovieCreateUpdateRequest(
  @NotBlank String title,
  String year,
  String rated,
  String released,
  String runtime,
  String genre,
  @NotBlank String director,
  @NotBlank String writer,
  String actors,
  String plot,
  String language,
  String country,
  String awards,
  String poster,
  String metascore,
  @NotNull @DecimalMin("0.0") @DecimalMax("10.0") Double imdbRating,
  String imdbVotes,
  String imdbID,
  @NotNull MovieType type
) {}

