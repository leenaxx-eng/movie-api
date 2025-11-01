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
import com.example.moviesapi.model.Actor;
import com.example.moviesapi.service.ActorService;

@RestController
@RequestMapping("/api/actors")
public class ActorController {

    private final ActorService actorService;

    public ActorController(ActorService actorService) {
        this.actorService = actorService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Actor createActor(@RequestBody ActorCreateRequest request) {
        Actor actor = new Actor(request.name(), request.birthDate());
        return actorService.createActor(actor);
    }

    @GetMapping
    public List<Actor> getAllActors(@RequestParam(required = false) String name) {
        if (name != null) return actorService.findByName(name);
        return actorService.getAllActors();
    }

    @GetMapping("/{id}")
    public Actor getActor(@PathVariable Long id) {
        return actorService.getActorById(id);
    }

    @PatchMapping("/{id}")
    public Actor updateActor(@PathVariable Long id, @RequestBody ActorPatchRequest request) {
        Actor patch = new Actor();
        patch.setName(request.name());
        patch.setBirthDate(request.birthDate());
        return actorService.updateActor(id, patch);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteActor(@PathVariable Long id,
                            @RequestParam(defaultValue = "false") boolean force) {
        actorService.deleteActor(id, force);
    }
    // --- BULK CREATE ---
@PostMapping("/bulk")
@ResponseStatus(HttpStatus.CREATED)
public List<Actor> createActorsBulk(@RequestBody List<ActorCreateRequest> requests) {
    return requests.stream()
            .map(req -> actorService.createActor(new Actor(req.name(), req.birthDate())))
            .toList();
}

}
