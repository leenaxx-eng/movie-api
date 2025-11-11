package com.example.moviesapi.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.moviesapi.dto.ActorCreateRequest;
import com.example.moviesapi.dto.ActorPatchRequest;
import com.example.moviesapi.dto.ActorResponse;
import com.example.moviesapi.service.ActorService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/actors")
public class ActorController {

    private final ActorService service;

    public ActorController(ActorService service) {
        this.service = service;
    }

    // ✅ CREATE BULK
    @PostMapping("/bulk")
    public List<ActorResponse> createBulk(@Valid @RequestBody List<ActorCreateRequest> requests) {
        return service.createBulk(requests);
    }

    // ✅ GET ALL / SEARCH
    @GetMapping
    public List<ActorResponse> getAll(@RequestParam(required = false) String name) {
        if (name != null && !name.isBlank()) {
            return service.findByName(name);
        }
        return service.getAll();
    }

    // ✅ GET ONE
    @GetMapping("/{id}")
    public ActorResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    // ✅ PATCH UPDATE
    @PatchMapping("/{id}")
    public ActorResponse patch(@PathVariable Long id, @Valid @RequestBody ActorPatchRequest request) {
        return service.patch(id, request);
    }

    // ✅ DELETE (force delete support)
 @DeleteMapping("/{id}")
public ResponseEntity<Void> deleteActor(
        @PathVariable Long id,
        @RequestParam(defaultValue = "false") boolean force
) {
    service.deleteActor(id, force);
    return ResponseEntity.noContent().build(); // ✅ 204 No Content, mitte 200
}

}
