package com.example.moviesapi.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.moviesapi.dto.ActorCreateRequest;
import com.example.moviesapi.dto.ActorPatchRequest;
import com.example.moviesapi.dto.ActorResponse;
import com.example.moviesapi.exception.ResourceNotFoundException;
import com.example.moviesapi.model.Actor;
import com.example.moviesapi.repository.ActorRepository;

@Service
@Transactional
public class ActorService {

    private final ActorRepository repo;

    public ActorService(ActorRepository repo) {
        this.repo = repo;
    }

    // ✅ Helper to convert to response DTO
    private ActorResponse toResponse(Actor actor) {
        return new ActorResponse(
                actor.getId(),
                actor.getName(),
                actor.getBirthDate(),
                actor.getMovies().size()
        );
    }

    // ✅ Helper to fetch or fail
    private Actor getActorById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Actor not found: " + id));
    }

    // ✅ CREATE ACTOR (no duplicates)
    public ActorResponse createActor(Actor actor) {

        if (actor.getId() != null && repo.existsById(actor.getId())) {
            throw new IllegalStateException("Actor with ID " + actor.getId() + " already exists");
        }

        if (!repo.findByNameContainingIgnoreCase(actor.getName()).isEmpty()) {
            throw new IllegalStateException("Actor with name '" + actor.getName() + "' already exists");
        }

        return toResponse(repo.save(actor));
    }

    // ✅ CREATE BULK ACTORS
    public List<ActorResponse> createBulk(List<ActorCreateRequest> requests) {
        List<Actor> actors = requests.stream()
                .map(req -> {

                    if (req.id() != null && repo.existsById(req.id())) {
                        throw new IllegalStateException("Actor with ID " + req.id() + " already exists");
                    }

                    if (!repo.findByNameContainingIgnoreCase(req.name()).isEmpty()) {
                        throw new IllegalStateException("Actor with name '" + req.name() + "' already exists");
                    }

                    Actor actor = new Actor(req.name(), req.birthDate());

                    if (req.id() != null) {
                        actor.setId(req.id());
                    }

                    return actor;
                })
                .toList();

        return repo.saveAll(actors).stream().map(this::toResponse).toList();
    }

    // ✅ GET ALL
    public List<ActorResponse> getAll() {
        return repo.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    // ✅ FIND BY NAME
    public List<ActorResponse> findByName(String name) {
        return repo.findByNameContainingIgnoreCase(name)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ✅ GET ONE
    public ActorResponse getById(Long id) {
        return toResponse(getActorById(id));
    }

    // ✅ PATCH UPDATE
    public ActorResponse patch(Long id, ActorPatchRequest req) {
        Actor actor = getActorById(id);

        if (req.name() != null) actor.setName(req.name());
        if (req.birthDate() != null) actor.setBirthDate(req.birthDate());

        return toResponse(repo.save(actor));
    }

    // ✅ DELETE (with force option)
    public void deleteActor(Long id, boolean force) {
        Actor actor = getActorById(id);

        int movieCount = actor.getMovies().size();

        if (!force && movieCount > 0) {
            throw new IllegalStateException(
                    "Unable to delete actor '" + actor.getName() +
                    "' as they are associated with " + movieCount + " movies"
            );
        }

        if (force) {
            actor.getMovies().forEach(movie -> movie.getActors().remove(actor));
            actor.getMovies().clear();
        }

        repo.delete(actor);
    }
}
