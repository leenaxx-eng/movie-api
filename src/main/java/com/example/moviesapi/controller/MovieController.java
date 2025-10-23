package com.example.moviesapi.controller;

import com.example.moviesapi.dto.MovieCreateRequest;
import com.example.moviesapi.dto.MoviePatchRequest;
import com.example.moviesapi.model.Movie;
import com.example.moviesapi.service.MovieService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    // --- CREATE ---
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Movie createMovie(@RequestBody MovieCreateRequest request) {
        Movie movie = new Movie(
                request.title(),
                request.releaseYear(),
                request.duration()
        );
        return movieService.createMovie(movie, request.genreIds(), request.actorIds());
    }

    // --- READ ALL ---
    @GetMapping
    public List<Movie> getAllMovies(@RequestParam(required = false) String title) {
        if (title != null) {
            return movieService.searchByTitle(title);
        }
        return movieService.getAllMovies();
    }

    // --- READ ONE ---
    @GetMapping("/{id}")
    public Movie getMovieById(@PathVariable Long id) {
        return movieService.getMovieById(id);
    }

    // --- UPDATE (PATCH) ---
    @PatchMapping("/{id}")
    public Movie updateMovie(@PathVariable Long id, @RequestBody MoviePatchRequest request) {
        Movie patch = new Movie();
        patch.setTitle(request.title());
        patch.setReleaseYear(request.releaseYear());
        patch.setDuration(request.duration());
        return movieService.updateMovie(id, patch, request.genreIds(), request.actorIds());
    }

    // --- DELETE ---
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMovie(@PathVariable Long id,
                            @RequestParam(defaultValue = "false") boolean force) {
        movieService.deleteMovie(id, force);
    }
}
