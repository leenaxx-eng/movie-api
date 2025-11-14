package com.example.moviesapi.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.moviesapi.dto.ActorCreateRequest;
import com.example.moviesapi.dto.ActorPatchRequest;
import com.example.moviesapi.dto.ActorResponse;
import com.example.moviesapi.dto.PagedResponse;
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

    // Helper: convert Entity -> DTO
    private ActorResponse toResponse(Actor actor) {
        return new ActorResponse(
                actor.getId(),
                actor.getName(),
                actor.getBirthDate(),
                actor.getMovies().size()
        );
    }

    // Helper: find actor or throw 404
    private Actor getActorById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Actor not found: " + id));
    }

    // CREATE a single actor
    public ActorResponse createActor(ActorCreateRequest req) {
        if (!repo.findByNameContainingIgnoreCase(req.name()).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Actor with name '" + req.name() + "' already exists"
            );
        }

        Actor actor = new Actor(req.name(), req.birthDate());
        return toResponse(repo.save(actor));
    }

    // BULK CREATE – create multiple actors at once
    public List<ActorResponse> createBulk(List<ActorCreateRequest> requests) {
        List<Actor> actors = requests.stream()
                .map(req -> {
                    if (!repo.findByNameContainingIgnoreCase(req.name()).isEmpty()) {
                        throw new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Actor with name '" + req.name() + "' already exists"
                        );
                    }
                    return new Actor(req.name(), req.birthDate());
                })
                .toList();

        return repo.saveAll(actors).stream()
                .map(this::toResponse)
                .toList();
    }

    // GET ALL (without pagination)
    public List<ActorResponse> getAll() {
        return repo.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    // GET ALL (with pagination)
    public PagedResponse<ActorResponse> getAllPaged(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Actor> actorPage = repo.findAll(pageable);

        List<ActorResponse> content = actorPage.getContent().stream()
                .map(this::toResponse)
                .toList();

        return new PagedResponse<>(
                content,
                actorPage.getNumber(),
                actorPage.getSize(),
                actorPage.getTotalElements(),
                actorPage.getTotalPages()
        );
    }

    // SEARCH actors by name (case-insensitive, no pagination)
    public List<ActorResponse> findByName(String name) {
        return repo.findByNameContainingIgnoreCase(name)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // GET ONE
    public ActorResponse getById(Long id) {
        return toResponse(getActorById(id));
    }

    // PATCH UPDATE
    public ActorResponse patch(Long id, ActorPatchRequest req) {
        Actor actor = getActorById(id);

        if (req.name() != null) actor.setName(req.name());
        if (req.birthDate() != null) actor.setBirthDate(req.birthDate());

        return toResponse(repo.save(actor));
    }

    // DELETE actor (supports force delete)
    @Transactional
    public void deleteActor(Long id, boolean force) {
        Actor actor = getActorById(id);
        int movieCount = actor.getMovies().size();

        // If force=false and actor is associated with movies → block deletion
        if (!force && movieCount > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to delete actor '" + actor.getName() +
                            "' as they are associated with " + movieCount + " movies."
            );
        }

        // If force=true → remove all relations before deleting
        if (force) {
            actor.getMovies().forEach(movie -> movie.getActors().remove(actor));
            actor.getMovies().clear();
        }

        repo.delete(actor);
    }
}
