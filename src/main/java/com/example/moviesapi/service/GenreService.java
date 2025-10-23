package com.example.moviesapi.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.moviesapi.exception.ResourceNotFoundException;
import com.example.moviesapi.model.Genre;
import com.example.moviesapi.repository.GenreRepository;
import com.example.moviesapi.repository.MovieRepository;

@Service
@Transactional
public class GenreService {

    private final GenreRepository genreRepository;
    private final MovieRepository movieRepository;

    public GenreService(GenreRepository genreRepository, MovieRepository movieRepository) {
        this.genreRepository = genreRepository;
        this.movieRepository = movieRepository;
    }

    public List<Genre> getAllGenres() {
        return genreRepository.findAll();
    }

    public Genre getGenreById(Long id) {
        return genreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Genre with id " + id + " not found"));
    }

    public List<Genre> findByName(String name) {
        return genreRepository.findByNameContainingIgnoreCase(name);
    }

    public Genre createGenre(Genre genre) {
        return genreRepository.save(genre);
    }

    public Genre updateGenre(Long id, Genre updatedData) {
        Genre genre = getGenreById(id);
        if (updatedData.getName() != null) genre.setName(updatedData.getName());
        return genreRepository.save(genre);
    }

    public void deleteGenre(Long id, boolean force) {
        Genre genre = getGenreById(id);

        if (!force && !genre.getMovies().isEmpty()) {
            throw new IllegalStateException("Unable to delete genre '" + genre.getName()
                    + "' because it is linked to movies.");
        }

        if (force) {
            genre.getMovies().forEach(movie -> movie.getGenres().remove(genre));
            genre.getMovies().clear();
        }

        genreRepository.delete(genre);
    }
}
