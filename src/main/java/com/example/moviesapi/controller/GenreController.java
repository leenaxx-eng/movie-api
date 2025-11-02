package com.example.moviesapi.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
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

   @PostMapping("/bulk")
public List<GenreResponse> createBulk(
        @Valid @RequestBody List<GenreCreateRequest> requests) {
    return service.createBulk(requests);
}


    @PatchMapping("/{id}")
    public GenreResponse patch(
            @PathVariable Long id,
            @Valid @RequestBody GenrePatchRequest request) {
        return service.patch(id, request);
    }

@GetMapping("/{id}")
public GenreResponse getById(@PathVariable Long id) {
    return service.getById(id);
}

@GetMapping
public List<GenreResponse> getAll() {
    return service.getAll();
}
}
