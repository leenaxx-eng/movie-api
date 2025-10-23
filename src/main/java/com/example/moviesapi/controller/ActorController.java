package com.example.moviesapi.controller;

import com.example.moviesapi.dto.*;
import com.example.moviesapi.model.Actor;
import com.example.moviesapi.service.ActorService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
}
