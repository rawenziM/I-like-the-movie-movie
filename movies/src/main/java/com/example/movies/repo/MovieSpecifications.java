package com.example.movies.repo;
import com.example.movies.domain.Movie;
import com.example.movies.domain.MovieType;
import org.springframework.data.jpa.domain.Specification;
public class MovieSpecifications {
  public static Specification<Movie> imdbGte(Double min){
    return (r,q,cb) -> min==null ? null : cb.greaterThanOrEqualTo(r.get("imdbRating"), min);
  }
  public static Specification<Movie> byType(MovieType type){
    return (r,q,cb) -> type==null ? null : cb.equal(r.get("type"), type);
  }
  public static Specification<Movie> byDirector(String director){
    return (r,q,cb) -> (director==null || director.isBlank()) ? null
            : cb.equal(cb.lower(r.get("director")), director.toLowerCase());
  }
}

