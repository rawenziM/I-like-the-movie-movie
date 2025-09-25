


// // src/main/java/com/example/movies/web/MoviesController.java
// package com.example.movies.web;

// import com.example.movies.dto.MovieDto;
// import com.example.movies.service.MovieHBaseService;
// import org.springframework.http.HttpStatus;
// import org.springframework.web.bind.annotation.*;

// import java.util.List;

// @RestController
// @RequestMapping("/api/movies")
// public class MoviesController {

//     private final MovieHBaseService svc;

//     public MoviesController(MovieHBaseService svc) {
//         this.svc = svc;
//     }

//     @GetMapping
//     public List<MovieDto> list(@RequestParam(required = false) String q,
//                                @RequestParam(required = false) Double imdbMin,
//                                @RequestParam(required = false) String type,
//                                @RequestParam(required = false) String director,
//                                @RequestParam(defaultValue = "200") int size) {
//         return svc.fetchFromHBase(q, imdbMin, type, director, size);
//     }

//     @PostMapping
//     @ResponseStatus(HttpStatus.CREATED)
//     public MovieDto create(@RequestBody MovieDto body) {
//         return svc.create(body);
//     }
// }
package com.example.movies.web;

import com.example.movies.dto.MovieDto;
import com.example.movies.service.MovieHBaseService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(value = "/api/movies", produces = "application/json")
public class MovieController {

    private final MovieHBaseService service;

    public MovieController(MovieHBaseService service) {
        this.service = service;
    }

    /** LIST */
    @GetMapping
    public List<MovieDto> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Double imdbMin,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String director,
            @RequestParam(defaultValue = "50") int size
    ) {
        return service.fetchFromHBase(q, imdbMin, type, director, size);
    }

    /** CREATE */
    @PostMapping(consumes = "application/json")
    public ResponseEntity<MovieDto> create(@RequestBody MovieDto dto) {
        MovieDto saved = service.create(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{rowKey}")
                .buildAndExpand(saved.getRowKey())
                .toUri();
        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.LOCATION, location.toString())
                .body(saved);
    }

    /** UPDATE (PUT) */
    @PutMapping(value = "/{rowKey}", consumes = "application/json")
    public MovieDto update(@PathVariable String rowKey, @RequestBody MovieDto dto) {
        dto.setRowKey(rowKey);
        return service.update(dto);
    }

    /** DELETE */
    @DeleteMapping("/{rowKey}")
    public ResponseEntity<Void> delete(@PathVariable String rowKey) {
        service.deleteByRowKey(rowKey);
        return ResponseEntity.noContent().build();
    }
}
