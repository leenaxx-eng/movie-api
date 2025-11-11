package com.example.moviesapi.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.moviesapi.dto.GenreCreateRequest;
import com.example.moviesapi.dto.GenrePatchRequest;
import com.example.moviesapi.dto.GenreResponse;
import com.example.moviesapi.model.Genre;
import com.example.moviesapi.repository.GenreRepository;

@Service
public class GenreService {

    private final GenreRepository repo;

    public GenreService(GenreRepository repo) {
        this.repo = repo;
    }

    // ✅ Leia žanr või viska 404
    private Genre getGenreById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Genre not found with ID: " + id
                ));
    }

    // ✅ Bulk create
    @Transactional
    public List<GenreResponse> createBulk(List<GenreCreateRequest> requests) {
        List<GenreResponse> responses = new ArrayList<>();

        for (GenreCreateRequest req : requests) {
            repo.findByNameIgnoreCase(req.name()).ifPresent(existing -> {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Genre already exists: " + req.name()
                );
            });

            Genre genre = new Genre(req.name());
            repo.save(genre);

            responses.add(new GenreResponse(
                    genre.getId(),
                    genre.getName(),
                    0
            ));
        }

        return responses;
    }

    // ✅ Get one
    public GenreResponse getById(Long id) {
        Genre genre = getGenreById(id);
        return new GenreResponse(
                genre.getId(),
                genre.getName(),
                genre.getMovies().size()
        );
    }

    // ✅ Get all
    public List<GenreResponse> getAll() {
        return repo.findAll().stream()
                .map(g -> new GenreResponse(
                        g.getId(),
                        g.getName(),
                        g.getMovies().size()
                ))
                .toList();
    }

    // ✅ Patch update
    @Transactional
    public GenreResponse patch(Long id, GenrePatchRequest req) {
        Genre genre = getGenreById(id);

        if (req.name() != null) {
            repo.findByNameIgnoreCase(req.name()).ifPresent(g -> {
                if (!g.getId().equals(id)) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Genre name already exists: " + req.name()
                    );
                }
            });
            genre.setName(req.name());
        }

        repo.save(genre);

        return new GenreResponse(
                genre.getId(),
                genre.getName(),
                genre.getMovies().size()
        );
    }

    // ✅ Delete + force delete
    @Transactional
    public void deleteGenre(Long id, boolean force) {
        Genre genre = getGenreById(id);

        // Kui force=false ja on seotud filme → 400
        if (!force && !genre.getMovies().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot delete genre '" + genre.getName() +
                    "' because it has " + genre.getMovies().size() + " associated movies."
            );
        }

        // Kui force=true → eemalda seosed filmidega
        if (force) {
            genre.getMovies().forEach(movie -> movie.getGenres().remove(genre));
            genre.getMovies().clear();
        }

        repo.delete(genre);
    }
}
