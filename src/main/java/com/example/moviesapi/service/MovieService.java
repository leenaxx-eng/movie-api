package com.example.moviesapi.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public MovieService(MovieRepository movieRepository, GenreRepository genreRepository, ActorRepository actorRepository) {
        this.movieRepository = movieRepository;
        this.genreRepository = genreRepository;
        this.actorRepository = actorRepository;
    }

    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    public Movie getMovieById(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie with id " + id + " not found"));
    }

    public List<Movie> findByGenre(Long genreId) {
        return movieRepository.findByGenres_Id(genreId);
    }

    public List<Movie> findByYear(int year) {
        return movieRepository.findByReleaseYear(year);
    }

    public List<Movie> findByActor(Long actorId) {
        return movieRepository.findByActors_Id(actorId);
    }

    public List<Movie> findByTitle(String title) {
        return movieRepository.findByTitleContainingIgnoreCase(title);
    }

    // 🔹 Lisa see meetod, et toetada MovieControlleri meetodit searchByTitle
    public List<Movie> searchByTitle(String title) {
        return movieRepository.findByTitleContainingIgnoreCase(title);
    }

    public Movie createMovie(Movie movie, List<Long> genreIds, List<Long> actorIds) {
        Set<Genre> genres = new HashSet<>(genreRepository.findAllById(genreIds));
        Set<Actor> actors = new HashSet<>(actorRepository.findAllById(actorIds));
        movie.setGenres(genres);
        movie.setActors(actors);
        return movieRepository.save(movie);
    }

    public Movie updateMovie(Long id, Movie updatedData, List<Long> genreIds, List<Long> actorIds) {
        Movie movie = getMovieById(id);

        if (updatedData.getTitle() != null) movie.setTitle(updatedData.getTitle());
        if (updatedData.getReleaseYear() != 0) movie.setReleaseYear(updatedData.getReleaseYear());
        if (updatedData.getDuration() != 0) movie.setDuration(updatedData.getDuration());

        if (genreIds != null) {
            Set<Genre> genres = new HashSet<>(genreRepository.findAllById(genreIds));
            movie.setGenres(genres);
        }

        if (actorIds != null) {
            Set<Actor> actors = new HashSet<>(actorRepository.findAllById(actorIds));
            movie.setActors(actors);
        }

        return movieRepository.save(movie);
    }

    public void deleteMovie(Long id, boolean force) {
        Movie movie = getMovieById(id);

        if (!force && (!movie.getActors().isEmpty() || !movie.getGenres().isEmpty())) {
            throw new IllegalStateException("Cannot delete movie '" + movie.getTitle()
                    + "' because it has related actors or genres.");
        }

        if (force) {
            movie.getActors().forEach(actor -> actor.getMovies().remove(movie));
            movie.getGenres().forEach(genre -> genre.getMovies().remove(movie));
            movie.getActors().clear();
            movie.getGenres().clear();
        }

        movieRepository.delete(movie);
    }
}
