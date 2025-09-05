package com.example.movies.domain;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
public enum MovieType { 
  MOVIE, SERIES;
  @JsonCreator
  public static MovieType fromString(String value) {
    if (value == null) return MOVIE;
    return switch (value.toLowerCase()) {
      case "movie" -> MOVIE;
      case "series" -> SERIES;
      default -> MOVIE;
    };
  }
  @JsonValue
  public String toValue() {
    return switch (this) {
      case MOVIE -> "movie";
      case SERIES -> "series";
    };
  }
}

