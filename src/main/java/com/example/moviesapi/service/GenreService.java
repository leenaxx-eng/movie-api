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

    // ✅ Helper – leia žanr ID järgi või viska 404
    private Genre getGenreById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Genre not found: " + id));
    }

    // ✅ BULK CREATE — fail if duplicate
    @Transactional
    public List<GenreResponse> createBulk(List<GenreCreateRequest> requests) {

        List<GenreResponse> responses = new ArrayList<>();

        for (GenreCreateRequest req : requests) {

            // Duplicate check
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

    // ✅ GET ONE
    public GenreResponse getById(Long id) {
        Genre genre = getGenreById(id);

        return new GenreResponse(
                genre.getId(),
                genre.getName(),
                genre.getMovies().size()
        );
    }

    // ✅ GET ALL
    public List<GenreResponse> getAll() {
        return repo.findAll().stream()
                .map(g -> new GenreResponse(
                        g.getId(),
                        g.getName(),
                        g.getMovies().size()
                ))
                .toList();
    }

    // ✅ FORCE DELETE (kustuta ainult kui force = true või kui pole filme)
    @Transactional
    public void deleteGenre(Long id, boolean force) {
        Genre genre = getGenreById(id);

        if (!force && !genre.getMovies().isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete genre '" + genre.getName() +
                    "' because it has " + genre.getMovies().size() + " associated movies."
            );
        }

        // Kui `force=true`, eemalda seosed filmidega
        if (force) {
            genre.getMovies().forEach(movie -> movie.getGenres().remove(genre));
            genre.getMovies().clear();
        }

        repo.delete(genre);
    }

    // ✅ PATCH
    @Transactional
    public GenreResponse patch(Long id, GenrePatchRequest req) {
        Genre genre = getGenreById(id);

        if (req.name() != null) {
            // kontroll kas nimi on juba kasutusel teisel id-l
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
}
