package com.example.movies.service;
import com.example.movies.domain.Movie;
import com.example.movies.domain.MovieType;
import com.example.movies.dto.MovieCreateUpdateRequest;
import com.example.movies.dto.MovieResponse;
import com.example.movies.repo.MovieRepository;
import com.example.movies.repo.MovieSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
@Service
public class MovieService {
  private final MovieRepository repo;
  public MovieService(MovieRepository repo){ this.repo = repo; }
  public Page<MovieResponse> getAll(Pageable p){
    return repo.findAll(p).map(MovieResponse::from);
  }
  public MovieResponse getById(Long id){
    Movie m = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Film bulunamadi"));
    return MovieResponse.from(m);
  }
  public Page<MovieResponse> filter(Double imdbMin, MovieType type, String director, Pageable p){
    Specification<Movie> spec = Specification
        .where(MovieSpecifications.imdbGte(imdbMin))
        .and(MovieSpecifications.byType(type))
        .and(MovieSpecifications.byDirector(director));
    return repo.findAll(spec, p).map(MovieResponse::from);
  }
  public Page<MovieResponse> searchByTitle(String q, Pageable p){
    String query = (q==null) ? "" : q;
    return repo.findByTitleContainingIgnoreCase(query, p).map(MovieResponse::from);
  }
  public MovieResponse create(MovieCreateUpdateRequest r){
    Movie m = new Movie();
    apply(m, r);
    return MovieResponse.from(repo.save(m));
  }
  public MovieResponse update(Long id, MovieCreateUpdateRequest r){
    Movie m = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("not found"));
    apply(m, r);
    return MovieResponse.from(repo.save(m));
  }
  public void delete(Long id){ repo.deleteById(id); }
  private void apply(Movie m, MovieCreateUpdateRequest r){
    m.setTitle(r.title());
    m.setYear(r.year());
    m.setRated(r.rated());
    m.setReleased(r.released());
    m.setRuntime(r.runtime());
    m.setGenre(r.genre());
    m.setDirector(r.director());
    m.setWriter(r.writer());
    m.setActors(r.actors());
    m.setPlot(r.plot());
    m.setLanguage(r.language());
    m.setCountry(r.country());
    m.setAwards(r.awards());
    m.setPoster(r.poster());
    m.setMetascore(r.metascore());
    m.setImdbRating(r.imdbRating());
    m.setImdbVotes(r.imdbVotes());
    m.setImdbID(r.imdbID());
    m.setType(r.type());
  }
}

