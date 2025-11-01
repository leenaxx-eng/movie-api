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

import com.example.moviesapi.dto.GenreCreateRequest;
import com.example.moviesapi.dto.GenrePatchRequest;
import com.example.moviesapi.model.Genre;
import com.example.moviesapi.service.GenreService;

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
// --- BULK CREATE WITH ID SUPPORT ---
@PostMapping("/bulk")
@ResponseStatus(HttpStatus.CREATED)
public List<Genre> createGenresBulk(@RequestBody List<Genre> genres) {
    return genres.stream()
            .map(genreService::createGenre)
            .toList();
}



}

