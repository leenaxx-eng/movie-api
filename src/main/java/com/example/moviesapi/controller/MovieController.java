package com.example.moviesapi.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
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

import com.example.moviesapi.dto.MovieCreateRequest;
import com.example.moviesapi.dto.MoviePatchRequest;
import com.example.moviesapi.model.Movie;
import com.example.moviesapi.service.MovieService;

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
    // --- BULK CREATE ---
@PostMapping("/bulk")
@ResponseStatus(HttpStatus.CREATED)
public List<Movie> createMoviesBulk(@RequestBody List<MovieCreateRequest> requests) {
    return requests.stream()
            .map(req -> {
                Movie movie = new Movie(
                        req.title(),
                        req.releaseYear(),
                        req.duration()
                );
                return movieService.createMovie(movie, req.genreIds(), req.actorIds());
            })
            .toList();
}

}
