package com.example.moviesapi.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.moviesapi.dto.MovieCreateRequest;
import com.example.moviesapi.dto.MoviePatchRequest;
import com.example.moviesapi.dto.MovieResponse;
import com.example.moviesapi.service.MovieService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieService service;

    public MovieController(MovieService service) {
        this.service = service;
    }

    // CREATE a single movie
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovieResponse create(@Valid @RequestBody MovieCreateRequest request) {
        return service.create(request);
    }

    // CREATE multiple movies at once
    @PostMapping("/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    public List<MovieResponse> createBulk(@Valid @RequestBody List<MovieCreateRequest> requests) {
        return requests.stream()
                .map(service::create)
                .toList();
    }

    // GET MOVIES (FILTERED OR PAGINATED)
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public Object getMovies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long genre,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Long actor,
            @RequestParam(required = false) String title
    ) {

        // FILTER MODE (filters disable pagination)
        if (genre != null) return service.getMoviesByGenre(genre);
        if (year != null) return service.getMoviesByYear(year);
        if (actor != null) return service.getMoviesByActor(actor);
        if (title != null && !title.isBlank()) return service.searchByTitle(title);

        // PAGINATION VALIDATION
        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page index must be >= 0"
            );
        }

        if (size <= 0 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 100"
            );
        }

        return service.getAllMoviesPaged(page, size);
    }

    // GET ALL MOVIES without pagination
    @GetMapping("/all")
    @ResponseStatus(HttpStatus.OK)
    public List<MovieResponse> getAllMovies() {
        return service.getAllMovies();
    }

    // GET ONE MOVIE BY ID
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public MovieResponse getMovieById(@PathVariable Long id) {
        return service.getMovieById(id);
    }

    // UPDATE (PATCH)
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public MovieResponse updateMovie(
            @PathVariable Long id,
            @Valid @RequestBody MoviePatchRequest request
    ) {
        return service.updateMovie(id, request);
    }

    // DELETE MOVIE (supports force delete)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMovie(
            @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean force
    ) {
        service.deleteMovie(id, force);
        return ResponseEntity.noContent().build();
    }

    // GET ACTORS FOR A SPECIFIC MOVIE
    @GetMapping("/{id}/actors")
    public List<String> getActorsByMovie(@PathVariable Long id) {
        return service.getMovieById(id).actors();
    }

    // 🎲 RANDOM MOVIE ENDPOINT (returns MovieResponse)
    @GetMapping("/random")
    public ResponseEntity<MovieResponse> getRandomMovie() {
        return ResponseEntity.ok(service.getRandomMovie());
    }
}
