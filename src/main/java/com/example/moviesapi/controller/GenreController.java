package com.example.moviesapi.controller;

import com.example.moviesapi.dto.*;
import com.example.moviesapi.model.Genre;
import com.example.moviesapi.service.GenreService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/genres")
public class GenreController {

    private final GenreService genreService;

    public GenreController(GenreService genreService) {
        this.genreService = genreService;
    }

    // --- CREATE ---
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Genre createGenre(@RequestBody GenreCreateRequest request) {
        Genre genre = new Genre(request.name());
        return genreService.createGenre(genre);
    }

    // --- READ ALL ---
    @GetMapping
    public List<Genre> getAllGenres(@RequestParam(required = false) String name) {
        if (name != null) return genreService.findByName(name);
        return genreService.getAllGenres();
    }

    // --- READ ONE ---
    @GetMapping("/{id}")
    public Genre getGenre(@PathVariable Long id) {
        return genreService.getGenreById(id);
    }

    // --- UPDATE ---
    @PatchMapping("/{id}")
    public Genre updateGenre(@PathVariable Long id, @RequestBody GenrePatchRequest request) {
        Genre patch = new Genre();
        patch.setName(request.name());
        return genreService.updateGenre(id, patch);
    }

    // --- DELETE ---
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGenre(@PathVariable Long id,
                            @RequestParam(defaultValue = "false") boolean force) {
        genreService.deleteGenre(id, force);
    }
}
