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

    // ✅ BULK CREATE — fail if duplicate found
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

    // ✅ GET ONE
    public GenreResponse getById(Long id) {
        Genre genre = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Genre not found: " + id));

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

    // ✅ PATCH
    @Transactional
    public GenreResponse patch(Long id, GenrePatchRequest req) {
        Genre genre = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Genre not found: " + id));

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
}
