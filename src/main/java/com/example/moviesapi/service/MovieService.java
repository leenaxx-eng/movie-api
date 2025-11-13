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

    // 🔹 Helper: teisendab Entity -> DTO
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

    // ✅ 1️⃣ GET ALL MOVIES (ainus, mis kasutab paginatsiooni)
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
// ✅ GET ALL MOVIES (ilma paginationita)
public List<MovieResponse> getAllMovies() {
    return movieRepository.findAll().stream()
            .map(this::toResponse)
            .toList();
}

    // ✅ 2️⃣ GET ONE MOVIE BY ID
    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Movie with id " + id + " not found"));
        return toResponse(movie);
    }

    // ✅ 3️⃣ GET MOVIES BY GENRE (ILMA paginationita)
    public List<MovieResponse> getMoviesByGenre(Long genreId) {
        return movieRepository.findByGenres_Id(genreId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ✅ 4️⃣ GET MOVIES BY YEAR (ILMA paginationita)
    public List<MovieResponse> getMoviesByYear(Integer year) {
        return movieRepository.findByReleaseYear(year)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ✅ 5️⃣ GET MOVIES BY ACTOR (ILMA paginationita)
    public List<MovieResponse> getMoviesByActor(Long actorId) {
        return movieRepository.findByActors_Id(actorId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ✅ 6️⃣ SEARCH BY TITLE (ILMA paginationita)
    public List<MovieResponse> searchByTitle(String title) {
        return movieRepository.findByTitleContainingIgnoreCase(title)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ✅ 7️⃣ CREATE MOVIE
    public MovieResponse create(MovieCreateRequest request) {
        // Kontroll duplikaatide vastu
        if (movieRepository.existsByTitleIgnoreCaseAndReleaseYearAndDuration(
                request.title(), request.releaseYear(), request.duration())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Movie '" + request.title() + "' (" + request.releaseYear() +
                            ", " + request.duration() + "min) already exists."
            );
        }

        // Loome uue Movie-objekti
        Movie movie = new Movie(request.title(), request.releaseYear(), request.duration());

        // Seome žanrid ja näitlejad
        Set<Genre> genres = request.genreIds() == null ? new HashSet<>() :
                new HashSet<>(genreRepository.findAllById(request.genreIds()));
        Set<Actor> actors = request.actorIds() == null ? new HashSet<>() :
                new HashSet<>(actorRepository.findAllById(request.actorIds()));

        movie.setGenres(genres);
        movie.setActors(actors);

        // Salvestame ja tagastame vastuse
        return toResponse(movieRepository.save(movie));
    }

    // ✅ 8️⃣ UPDATE MOVIE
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

    // ✅ 9️⃣ DELETE MOVIE
   @Transactional
public void deleteMovie(Long id, boolean force) {
    Movie movie = movieRepository.findById(id)
            .orElseThrow(() ->
                    new ResourceNotFoundException("Movie with id " + id + " not found"));

    // ⭐ SUNDLAADIME seosed – VÄGA OLULINE!
    movie.getActors().size();
    movie.getGenres().size();

    boolean hasRelations = !movie.getActors().isEmpty() || !movie.getGenres().isEmpty();

    // Kui force=false ja on seotud andmeid → 400 Bad Request
    if (!force && hasRelations) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Cannot delete movie '" + movie.getTitle() +
                        "' because it has associated actors or genres."
        );
    }

    // Kui force=true → eemalda kõik seosed
    if (force) {
        movie.getActors().forEach(actor -> actor.getMovies().remove(movie));
        movie.getGenres().forEach(genre -> genre.getMovies().remove(movie));
        movie.getActors().clear();
        movie.getGenres().clear();
    }

    movieRepository.delete(movie);
}
}