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

import com.example.moviesapi.dto.GenreCreateRequest;
import com.example.moviesapi.dto.GenrePatchRequest;
import com.example.moviesapi.dto.GenreResponse;
import com.example.moviesapi.service.GenreService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/genres")
public class GenreController {

    private final GenreService service;

    public GenreController(GenreService service) {
        this.service = service;
    }

    // ✅ Create bulk genres
    @PostMapping("/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    public List<GenreResponse> createBulk(@Valid @RequestBody List<GenreCreateRequest> requests) {
        return service.createBulk(requests);
    }

    // ✅ Partial update
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public GenreResponse patch(@PathVariable Long id, @Valid @RequestBody GenrePatchRequest request) {
        return service.patch(id, request);
    }

    // ✅ Get one genre
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public GenreResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    // ✅ Get all genres
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<GenreResponse> getAll() {
        return service.getAll();
    }

    // ✅ DELETE — tagastab alati 204 No Content kui kustutus õnnestub
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGenre(
            @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean force
    ) {
        service.deleteGenre(id, force);
        return ResponseEntity.noContent().build(); // täpselt 204 No Content
    }
}
