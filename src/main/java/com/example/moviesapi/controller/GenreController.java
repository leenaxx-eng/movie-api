package com.example.moviesapi.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.moviesapi.dto.GenreCreateRequest;
import com.example.moviesapi.dto.GenrePatchRequest;
import com.example.moviesapi.dto.GenreResponse;
import com.example.moviesapi.service.GenreService;

import jakarta.validation.Valid;

@RestController // Märgib, et tegemist on REST API kontrolleriga, mis tagastab JSON-i
@RequestMapping("/api/genres") // Baastee kõigile žanri endpointidele
public class GenreController {

    private final GenreService service; // Service kiht rakenduse loogika jaoks

    // ✅ Dependency Injection — Spring annab GenreService instantsi siia automaatselt
    public GenreController(GenreService service) {
        this.service = service;
    }

    // ✅ BULK CREATE — lisab mitu žanrit korraga
    // @Valid kontrollib sisendeid (nt nimi peab olema pikkusega 2–100)
    @PostMapping("/bulk")
    public List<GenreResponse> createBulk(
            @Valid @RequestBody List<GenreCreateRequest> requests) {
        return service.createBulk(requests);
    }

    // ✅ PARTIAL UPDATE (PATCH) — muudab ainult antud välju
    @PatchMapping("/{id}")
    public GenreResponse patch(
            @PathVariable Long id,               // Loeb ID URL-ist
            @Valid @RequestBody GenrePatchRequest request // Valideerib sisendi
    ) {
        return service.patch(id, request);
    }

    // ✅ GET ONE GENRE — otsib ühe žanri ID järgi
    @GetMapping("/{id}")
    public GenreResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    // ✅ GET ALL GENRES — tagastab kõik žanrid
    @GetMapping
    public List<GenreResponse> getAll() {
        return service.getAll();

    }

@DeleteMapping("/{id}")
public void deleteGenre(
        @PathVariable Long id,
        @RequestParam(defaultValue = "false") boolean force
) {
    service.deleteGenre(id, force);
}


    }

