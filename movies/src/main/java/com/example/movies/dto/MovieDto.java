package com.example.movies.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class MovieDto {
  private String rowKey;     // m#000001 ...
  private String title;
  private String year;
  private String rated;
  private String released;
  private String runtime;
  private String genre;
  private String director;
  private String writer;
  private String actors;
  private String plot;
  private String language;
  private String country;
  private String awards;
  private String poster;
  private String metascore;
  private Double imdbRating;
  private String imdbVotes;
  private String imdbID;
  private String type;       // movie / series
}
