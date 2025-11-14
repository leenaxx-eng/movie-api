package com.example.moviesapi.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.moviesapi.dto.GenreCreateRequest;
import com.example.moviesapi.dto.GenrePatchRequest;
import com.example.moviesapi.dto.GenreResponse;
import com.example.moviesapi.dto.PagedResponse;
import com.example.moviesapi.model.Genre;
import com.example.moviesapi.repository.GenreRepository;

@Service
@Transactional
public class GenreService {

    private final GenreRepository repo;

    public GenreService(GenreRepository repo) {
        this.repo = repo;
    }

    // Helper: finds a genre or throws 404
    private Genre getGenreById(Long id) {
        return repo.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Genre not found with ID: " + id
                        ));
    }

    // CREATE a single genre
    public GenreResponse createOne(GenreCreateRequest req) {
        // Check for duplicates
        repo.findByNameIgnoreCase(req.name()).ifPresent(g -> {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Genre already exists: " + req.name()
            );
        });

        Genre genre = new Genre(req.name());
        repo.save(genre);

        return new GenreResponse(
                genre.getId(),
                genre.getName(),
                genre.getMovies().size()
        );
    }

    // CREATE multiple genres (bulk create)
    public List<GenreResponse> createBulk(List<GenreCreateRequest> requests) {
        List<GenreResponse> responses = new ArrayList<>();

        for (GenreCreateRequest req : requests) {

            // Check for duplicates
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

    // GET ONE
    public GenreResponse getById(Long id) {
        Genre genre = getGenreById(id);

        return new GenreResponse(
                genre.getId(),
                genre.getName(),
                genre.getMovies().size()
        );
    }

    // GET ALL (with pagination)
    public PagedResponse<GenreResponse> getAllPaged(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Genre> genrePage = repo.findAll(pageable);

        List<GenreResponse> content = genrePage.getContent().stream()
                .map(g -> new GenreResponse(
                        g.getId(),
                        g.getName(),
                        g.getMovies().size()
                ))
                .toList();

        return new PagedResponse<>(
                content,
                genrePage.getNumber(),
                genrePage.getSize(),
                genrePage.getTotalElements(),
                genrePage.getTotalPages()
        );
    }

    // GET ALL (no pagination)
    public List<GenreResponse> getAll() {
        return repo.findAll().stream()
                .map(g -> new GenreResponse(
                        g.getId(),
                        g.getName(),
                        g.getMovies().size()
                ))
                .toList();
    }

    // UPDATE (PATCH)
    public GenreResponse patch(Long id, GenrePatchRequest req) {
        Genre genre = getGenreById(id);

        if (req.name() != null) {

            // Check for duplicate name
            repo.findByNameIgnoreCase(req.name()).ifPresent(existing -> {
                if (!existing.getId().equals(id)) {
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

    // DELETE (supports force delete)
    public void deleteGenre(Long id, boolean force) {
        Genre genre = getGenreById(id);
        int movieCount = genre.getMovies().size();

        // If force=false → cannot delete genres with associated movies
        if (!force && movieCount > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to delete genre '" + genre.getName() +
                            "' as it is associated with " + movieCount + " movies."
            );
        }

        // If force=true → remove all movie associations before deletion
        if (force) {
            genre.getMovies().forEach(movie -> movie.getGenres().remove(genre));
            genre.getMovies().clear();
        }

        repo.delete(genre);
    }
}
