package com.example.moviesapi.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.moviesapi.dto.MovieCreateRequest;
import com.example.moviesapi.dto.MoviePatchRequest;
import com.example.moviesapi.dto.MovieResponse;
import com.example.moviesapi.dto.PagedResponse;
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

    // Helper: convert Entity -> DTO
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

    // GET ALL MOVIES (with pagination)
    public PagedResponse<MovieResponse> getAllMoviesPaged(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Movie> moviePage = movieRepository.findAll(pageable);

        List<MovieResponse> content = moviePage.getContent().stream()
                .map(this::toResponse)
                .toList();

        return new PagedResponse<>(
                content,
                moviePage.getNumber(),
                moviePage.getSize(),
                moviePage.getTotalElements(),
                moviePage.getTotalPages()
        );
    }

    // GET ALL MOVIES (without pagination)
    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    // GET ONE MOVIE BY ID
    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Movie with id " + id + " not found"));
        return toResponse(movie);
    }

    // GET MOVIES BY GENRE (no pagination)
    public List<MovieResponse> getMoviesByGenre(Long genreId) {
        return movieRepository.findByGenres_Id(genreId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // GET MOVIES BY YEAR (no pagination)
    public List<MovieResponse> getMoviesByYear(Integer year) {
        return movieRepository.findByReleaseYear(year)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // GET MOVIES BY ACTOR (no pagination)
    public List<MovieResponse> getMoviesByActor(Long actorId) {
        return movieRepository.findByActors_Id(actorId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // SEARCH BY TITLE (no pagination)
    public List<MovieResponse> searchByTitle(String title) {
        return movieRepository.findByTitleContainingIgnoreCase(title)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // CREATE MOVIE
    public MovieResponse create(MovieCreateRequest request) {
        // Check for duplicates
        if (movieRepository.existsByTitleIgnoreCaseAndReleaseYearAndDuration(
                request.title(), request.releaseYear(), request.duration())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Movie '" + request.title() + "' (" + request.releaseYear() +
                            ", " + request.duration() + "min) already exists."
            );
        }

        // Create a new Movie object
        Movie movie = new Movie(request.title(), request.releaseYear(), request.duration());

        // Attach genres and actors
        Set<Genre> genres = request.genreIds() == null ? new HashSet<>() :
                new HashSet<>(genreRepository.findAllById(request.genreIds()));
        Set<Actor> actors = request.actorIds() == null ? new HashSet<>() :
                new HashSet<>(actorRepository.findAllById(request.actorIds()));

        movie.setGenres(genres);
        movie.setActors(actors);

        // Save and return the response
        return toResponse(movieRepository.save(movie));
    }

    // UPDATE MOVIE (PATCH)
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

    // DELETE MOVIE
    @Transactional
    public void deleteMovie(Long id, boolean force) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Movie with id " + id + " not found"));

        // Force-load associations – IMPORTANT for bidirectional relations
        movie.getActors().size();
        movie.getGenres().size();

        boolean hasRelations = !movie.getActors().isEmpty() || !movie.getGenres().isEmpty();

        // If force=false and movie has relations → return 400 Bad Request
        if (!force && hasRelations) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot delete movie '" + movie.getTitle() +
                            "' because it has associated actors or genres."
            );
        }

        // If force=true → detach all relations before deleting
        if (force) {
            movie.getActors().forEach(actor -> actor.getMovies().remove(movie));
            movie.getGenres().forEach(genre -> genre.getMovies().remove(movie));
            movie.getActors().clear();
            movie.getGenres().clear();
        }

        movieRepository.delete(movie);
    }
}
