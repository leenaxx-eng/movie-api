package com.example.moviesapi.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.moviesapi.dto.MovieCreateRequest;
import com.example.moviesapi.dto.MoviePatchRequest;
import com.example.moviesapi.dto.MovieResponse;
import com.example.moviesapi.exception.ResourceNotFoundException;
import com.example.moviesapi.model.Actor;
import com.example.moviesapi.model.Genre;
import com.example.moviesapi.model.Movie;
import com.example.moviesapi.repository.ActorRepository;
import com.example.moviesapi.repository.GenreRepository;
import com.example.moviesapi.repository.MovieRepository;

@Service
@Transactional
public class MovieService {

    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;
    private final ActorRepository actorRepository;

    public MovieService(
            MovieRepository movieRepository,
            GenreRepository genreRepository,
            ActorRepository actorRepository) {
        this.movieRepository = movieRepository;
        this.genreRepository = genreRepository;
        this.actorRepository = actorRepository;
    }

    // ✅ Convert entity to DTO
    private MovieResponse toResponse(Movie movie) {
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getReleaseYear(),
                movie.getDuration(),
                movie.getGenres().stream().map(Genre::getName).toList(),
                movie.getActors().stream().map(Actor::getName).toList()
        );
    }

    // ✅ GET ALL MOVIES
    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ✅ GET ONE (throws if not found)
    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Movie with id " + id + " not found"));
        return toResponse(movie);
    }

    // ✅ SEARCH SUPPORT
    public List<MovieResponse> searchByTitle(String title) {
        return movieRepository.findByTitleContainingIgnoreCase(title)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ✅ CREATE
    public MovieResponse create(MovieCreateRequest request) {

        if (movieRepository.existsByTitleIgnoreCaseAndReleaseYearAndDuration(
                request.title(), request.releaseYear(), request.duration())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Movie '" + request.title() + "' (" + request.releaseYear() +
                            ", " + request.duration() + "min) already exists."
            );
        }

        Movie movie = new Movie(request.title(), request.releaseYear(), request.duration());

        Set<Genre> genres = request.genreIds() == null ? new HashSet<>() :
                new HashSet<>(genreRepository.findAllById(request.genreIds()));

        Set<Actor> actors = request.actorIds() == null ? new HashSet<>() :
                new HashSet<>(actorRepository.findAllById(request.actorIds()));

        movie.setGenres(genres);
        movie.setActors(actors);

        return toResponse(movieRepository.save(movie));
    }

    // ✅ PATCH
    public MovieResponse updateMovie(Long id, MoviePatchRequest request) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Movie with id " + id + " not found"));

        if (request.title() != null) movie.setTitle(request.title());
        if (request.releaseYear() != null) movie.setReleaseYear(request.releaseYear());
        if (request.duration() != null) movie.setDuration(request.duration());

        if (request.genreIds() != null) {
            movie.setGenres(new HashSet<>(genreRepository.findAllById(request.genreIds())));
        }

        if (request.actorIds() != null) {
            movie.setActors(new HashSet<>(actorRepository.findAllById(request.actorIds())));
        }

        return toResponse(movieRepository.save(movie));
    }

    // ✅ GET MOVIES BY GENRE
    public List<MovieResponse> getMoviesByGenre(Long genreId) {
        return movieRepository.findByGenres_Id(genreId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ✅ GET MOVIES BY YEAR
    public List<MovieResponse> getMoviesByYear(Integer year) {
        return movieRepository.findByReleaseYear(year)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ✅ GET MOVIES BY ACTOR
    public List<MovieResponse> getMoviesByActor(Long actorId) {
        return movieRepository.findByActors_Id(actorId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ✅ DELETE MOVIE (with force delete option)
    @Transactional
    public void deleteMovie(Long id, boolean force) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Movie with id " + id + " not found"));

        boolean hasRelations = !movie.getActors().isEmpty() || !movie.getGenres().isEmpty();

        // Kui on seotud andmeid ja force=false → 400 Bad Request
        if (!force && hasRelations) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot delete movie '" + movie.getTitle() +
                            "' because it has associated actors or genres."
            );
        }

        // Kui force=true → eemalda kõik seosed enne kustutamist
        if (force) {
            movie.getActors().forEach(actor -> actor.getMovies().remove(movie));
            movie.getGenres().forEach(genre -> genre.getMovies().remove(movie));
            movie.getActors().clear();
            movie.getGenres().clear();
        }

        movieRepository.delete(movie);
    }
}
