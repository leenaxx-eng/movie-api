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
import com.example.moviesapi.dto.GenreResponse;
import com.example.moviesapi.dto.PagedResponse;
import com.example.moviesapi.service.GenreService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/genres")
public class GenreController {

    private final GenreService service;

    public GenreController(GenreService service) {
        this.service = service;
    }

    // CREATE a single genre
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GenreResponse create(@Valid @RequestBody GenreCreateRequest request) {
        return service.createOne(request);
    }

    // CREATE multiple genres at once
    @PostMapping("/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    public List<GenreResponse> createBulk(@Valid @RequestBody List<GenreCreateRequest> requests) {
        return service.createBulk(requests);
    }

    // GET ALL GENRES (with pagination)
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public PagedResponse<GenreResponse> getAllGenres(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return service.getAllPaged(page, size);
    }

    // GET ALL GENRES (without pagination)
    @GetMapping("/all")
    @ResponseStatus(HttpStatus.OK)
    public List<GenreResponse> getAllGenresNoPagination() {
        return service.getAll();
    }

    // GET ONE GENRE by ID
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public GenreResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    // UPDATE (PATCH) a genre
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public GenreResponse patch(
            @PathVariable Long id,
            @Valid @RequestBody GenrePatchRequest request
    ) {
        return service.patch(id, request);
    }

    // DELETE a genre (supports force deletion)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGenre(
            @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean force
    ) {
        service.deleteGenre(id, force);
    }
}
