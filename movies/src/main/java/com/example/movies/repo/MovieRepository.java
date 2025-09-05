package com.example.movies.repo;
import com.example.movies.domain.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.Optional;
public interface MovieRepository extends JpaRepository<Movie, Long>, JpaSpecificationExecutor<Movie> {
    Optional<Movie> findByTitle(String title);
    Page<Movie> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    boolean existsByTitleAndYear(String title, String year);
}

