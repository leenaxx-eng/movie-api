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

import com.example.moviesapi.dto.ActorCreateRequest;
import com.example.moviesapi.dto.ActorPatchRequest;
import com.example.moviesapi.dto.ActorResponse;
import com.example.moviesapi.dto.PagedResponse;
import com.example.moviesapi.service.ActorService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/actors")
public class ActorController {

    private final ActorService service;

    public ActorController(ActorService service) {
        this.service = service;
    }

    // CREATE a single actor
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ActorResponse create(@Valid @RequestBody ActorCreateRequest request) {
        return service.createActor(request);
    }

    // CREATE multiple actors at once
    @PostMapping("/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    public List<ActorResponse> createBulk(@Valid @RequestBody List<ActorCreateRequest> requests) {
        return service.createBulk(requests);
    }

    // GET ALL actors (with pagination)
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public PagedResponse<ActorResponse> getAllActors(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return service.getAllPaged(page, size);
    }

    // GET ALL actors (without pagination)
    @GetMapping("/all")
    @ResponseStatus(HttpStatus.OK)
    public List<ActorResponse> getAllActorsNoPagination() {
        return service.getAll();
    }

    // SEARCH actors by name (case-insensitive, no pagination)
    @GetMapping("/search")
    @ResponseStatus(HttpStatus.OK)
    public List<ActorResponse> searchByName(@RequestParam String name) {
        return service.findByName(name);
    }

    // GET ONE actor by ID
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ActorResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    // UPDATE actor (PATCH)
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ActorResponse patch(
            @PathVariable Long id,
            @Valid @RequestBody ActorPatchRequest request
    ) {
        return service.patch(id, request);
    }

    // DELETE actor (supports force delete)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteActor(
            @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean force
    ) {
        service.deleteActor(id, force);
    }
}
