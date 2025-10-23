package com.example.moviesapi.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.moviesapi.exception.ResourceNotFoundException;
import com.example.moviesapi.model.Actor;
import com.example.moviesapi.repository.ActorRepository;
import com.example.moviesapi.repository.MovieRepository;

@Service
@Transactional
public class ActorService {

    private final ActorRepository actorRepository;
    private final MovieRepository movieRepository;

    public ActorService(ActorRepository actorRepository, MovieRepository movieRepository) {
        this.actorRepository = actorRepository;
        this.movieRepository = movieRepository;
    }

    public List<Actor> getAllActors() {
        return actorRepository.findAll();
    }

    public Actor getActorById(Long id) {
        return actorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Actor with id " + id + " not found"));
    }

    public List<Actor> findByName(String name) {
        return actorRepository.findByNameContainingIgnoreCase(name);
    }

    public Actor createActor(Actor actor) {
        return actorRepository.save(actor);
    }

    public Actor updateActor(Long id, Actor updatedData) {
        Actor actor = getActorById(id);
        if (updatedData.getName() != null) actor.setName(updatedData.getName());
        if (updatedData.getBirthDate() != null) actor.setBirthDate(updatedData.getBirthDate());
        return actorRepository.save(actor);
    }

    public void deleteActor(Long id, boolean force) {
        Actor actor = getActorById(id);

        if (!force && !actor.getMovies().isEmpty()) {
            throw new IllegalStateException("Unable to delete actor '" + actor.getName()
                    + "' as they are associated with movies.");
        }

        if (force) {
            actor.getMovies().forEach(movie -> movie.getActors().remove(actor));
            actor.getMovies().clear();
        }

        actorRepository.delete(actor);
    }
}
