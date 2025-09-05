package com.example.movies.web;
import com.example.movies.domain.MovieType;
import com.example.movies.dto.MovieCreateUpdateRequest;
import com.example.movies.dto.MovieResponse;
import com.example.movies.service.MovieService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/movies")
public class MovieController {
  private final MovieService svc;
  public MovieController(MovieService svc){ this.svc = svc; }
  @GetMapping
  public Page<MovieResponse> all(@RequestParam(value="page", defaultValue="0") int page,
                                 @RequestParam(value="size", defaultValue="20") int size){
    return svc.getAll(PageRequest.of(page, size));
  }
  @GetMapping("/{id}")
  public MovieResponse getById(@PathVariable("id") Long id){
    return svc.getById(id);
  }
  @PostMapping
  public MovieResponse create(@Valid @RequestBody MovieCreateUpdateRequest req){
    return svc.create(req);
  }
  @PutMapping("/{id}")
  public MovieResponse update(@PathVariable("id") Long id, @Valid @RequestBody MovieCreateUpdateRequest req){
    return svc.update(id, req);
  }
  @DeleteMapping("/{id}")
  public void delete(@PathVariable("id") Long id){
    svc.delete(id);
  }
  @GetMapping("/filter")
  public Page<MovieResponse> filter(@RequestParam(value="imdbMin", required=false) Double imdbMin,
                                    @RequestParam(value="type", required=false) MovieType type,
                                    @RequestParam(value="director", required=false) String director,
                                    @RequestParam(value="page", defaultValue="0") int page,
                                    @RequestParam(value="size", defaultValue="20") int size){
    return svc.filter(imdbMin, type, director, PageRequest.of(page, size));
  }
  @GetMapping("/search")
  public Page<MovieResponse> search(@RequestParam(value="q") String q,
                                    @RequestParam(value="page", defaultValue="0") int page,
                                    @RequestParam(value="size", defaultValue="20") int size){
    return svc.searchByTitle(q, PageRequest.of(page, size));
  }
}

