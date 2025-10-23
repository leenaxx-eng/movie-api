package com.example.moviesapi.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.moviesapi.model.Movie;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {

    // Leia filmid žanri ID põhjal
    List<Movie> findByGenres_Id(Long genreId);

    // Leia filmid väljalaskeaasta põhjal
    List<Movie> findByReleaseYear(int releaseYear);

    // Leia filmid näitleja ID põhjal
    List<Movie> findByActors_Id(Long actorId);

    // Leia filmid osalise pealkirjaga (case-insensitive)
    List<Movie> findByTitleContainingIgnoreCase(String title);
}
