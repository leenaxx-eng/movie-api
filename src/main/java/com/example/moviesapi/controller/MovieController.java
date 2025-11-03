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
import com.example.moviesapi.dto.MovieResponse;
import com.example.moviesapi.service.MovieService;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    // ✅ CREATE MOVIE
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovieResponse create(@RequestBody MovieCreateRequest request) {
        return movieService.create(request);
    }

    // ✅ GET MOVIES WITH FILTERS (genre, year, actor, title)
    @GetMapping
    public List<MovieResponse> getMovies(
            @RequestParam(required = false) Long genre,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Long actor,
            @RequestParam(required = false) String title
    ) {
        if (genre != null) {
            return movieService.getMoviesByGenre(genre);
        }
        if (year != null) {
            return movieService.getMoviesByYear(year);
        }
        if (actor != null) {
            return movieService.getMoviesByActor(actor);
        }
        if (title != null && !title.isBlank()) {
            return movieService.searchByTitle(title);
        }

        return movieService.getAllMovies();
    }

    // ✅ GET ONE MOVIE BY ID
    @GetMapping("/{id}")
    public MovieResponse getMovieById(@PathVariable Long id) {
        return movieService.getMovieById(id);
    }

    // ✅ UPDATE MOVIE (PATCH)
    @PatchMapping("/{id}")
    public MovieResponse updateMovie(@PathVariable Long id, @RequestBody MoviePatchRequest request) {
        return movieService.updateMovie(id, request);
    }

    // ✅ DELETE MOVIE (normal OR force delete)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMovie(
            @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean force) {
        movieService.deleteMovie(id, force);
    }

    // ✅ BULK CREATE
    @PostMapping("/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    public List<MovieResponse> createBulk(@RequestBody List<MovieCreateRequest> requests) {
        return requests.stream()
                .map(movieService::create)
                .toList();
    }

    // ✅ GET ALL ACTORS FOR A MOVIE
@GetMapping("/{id}/actors")
public List<String> getActorsByMovie(@PathVariable Long id) {
    return movieService.getMovieById(id).actors();
}

}
