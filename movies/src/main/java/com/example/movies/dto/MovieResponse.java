package com.example.movies.dto;
import com.example.movies.domain.Movie;
import com.example.movies.domain.MovieType;
public record MovieResponse(
  Long id,
  String title,
  String year,
  String rated,
  String released,
  String runtime,
  String genre,
  String director,
  String writer,
  String actors,
  String plot,
  String language,
  String country,
  String awards,
  String poster,
  String metascore,
  Double imdbRating,
  String imdbVotes,
  String imdbID,
  MovieType type
){
  public static MovieResponse from(Movie m){
    return new MovieResponse(
      m.getId(),
      m.getTitle(),
      m.getYear(),
      m.getRated(),
      m.getReleased(),
      m.getRuntime(),
      m.getGenre(),
      m.getDirector(),
      m.getWriter(),
      m.getActors(),
      m.getPlot(),
      m.getLanguage(),
      m.getCountry(),
      m.getAwards(),
      m.getPoster(),
      m.getMetascore(),
      m.getImdbRating(),
      m.getImdbVotes(),
      m.getImdbID(),
      m.getType()
    );
  }
}

