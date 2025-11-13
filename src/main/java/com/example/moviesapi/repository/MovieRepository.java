package com.example.moviesapi.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.moviesapi.model.Movie;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {

    // 🔹 Leia filmid žanri järgi
    List<Movie> findByGenres_Id(Long genreId);

    // 🔹 Leia filmid aasta järgi
    List<Movie> findByReleaseYear(Integer releaseYear);

    // 🔹 Leia filmid näitleja järgi
    List<Movie> findByActors_Id(Long actorId);

    // 🔹 Leia filmid pealkirja järgi
    List<Movie> findByTitleContainingIgnoreCase(String title);

    // 🔹 Kontrolli duplikaate
    boolean existsByTitleIgnoreCaseAndReleaseYearAndDuration(String title, Integer releaseYear, Integer duration);
}
