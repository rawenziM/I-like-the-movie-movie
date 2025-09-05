package com.example.movies.domain;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
@Entity
public class Movie {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @NotBlank
  @JsonProperty("Title")
  private String title;
  @JsonProperty("Year")
  @Column(name = "movie_year")
  private String year;
  @JsonProperty("Rated")
  private String rated;
  @JsonProperty("Released")
  private String released;
  @JsonProperty("Runtime")
  private String runtime;
  @JsonProperty("Genre")
  private String genre;
  @NotBlank
  @JsonProperty("Director")
  private String director;
  @NotBlank
  @JsonProperty("Writer")
  private String writer;
  @JsonProperty("Actors")
  private String actors;
  @JsonProperty("Plot")
  @Column(length = 1000)
  private String plot;
  @JsonProperty("Language")
  private String language;
  @JsonProperty("Country")
  private String country;
  @JsonProperty("Awards")
  private String awards;
  @JsonProperty("Poster")
  private String poster;
  @JsonProperty("Metascore")
  private String metascore;
  @NotNull
  @JsonProperty("imdbRating")
  private Double imdbRating;
  @JsonProperty("imdbVotes")
  private String imdbVotes;
  @JsonProperty("imdbID")
  private String imdbID;
  @Enumerated(EnumType.STRING)
  @NotNull
  @JsonProperty("Type")
  private MovieType type;
  public Movie() {}
  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public String getYear() { return year; }
  public void setYear(String year) { this.year = year; }
  public String getRated() { return rated; }
  public void setRated(String rated) { this.rated = rated; }
  public String getReleased() { return released; }
  public void setReleased(String released) { this.released = released; }
  public String getRuntime() { return runtime; }
  public void setRuntime(String runtime) { this.runtime = runtime; }
  public String getGenre() { return genre; }
  public void setGenre(String genre) { this.genre = genre; }
  public String getDirector() { return director; }
  public void setDirector(String director) { this.director = director; }
  public String getWriter() { return writer; }
  public void setWriter(String writer) { this.writer = writer; }
  public String getActors() { return actors; }
  public void setActors(String actors) { this.actors = actors; }
  public String getPlot() { return plot; }
  public void setPlot(String plot) { this.plot = plot; }
  public String getLanguage() { return language; }
  public void setLanguage(String language) { this.language = language; }
  public String getCountry() { return country; }
  public void setCountry(String country) { this.country = country; }
  public String getAwards() { return awards; }
  public void setAwards(String awards) { this.awards = awards; }
  public String getPoster() { return poster; }
  public void setPoster(String poster) { this.poster = poster; }
  public String getMetascore() { return metascore; }
  public void setMetascore(String metascore) { this.metascore = metascore; }
  public Double getImdbRating() { return imdbRating; }
  public void setImdbRating(Double imdbRating) { this.imdbRating = imdbRating; }
  public String getImdbVotes() { return imdbVotes; }
  public void setImdbVotes(String imdbVotes) { this.imdbVotes = imdbVotes; }
  public String getImdbID() { return imdbID; }
  public void setImdbID(String imdbID) { this.imdbID = imdbID; }
  public MovieType getType() { return type; }
  public void setType(MovieType type) { this.type = type; }
}

