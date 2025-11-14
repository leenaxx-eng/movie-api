package com.example.moviesapi.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.moviesapi.model.Movie;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {

    // Find movies by genre ID
    List<Movie> findByGenres_Id(Long genreId);

    // Find movies by release year
    List<Movie> findByReleaseYear(Integer releaseYear);

    // Find movies by actor ID
    List<Movie> findByActors_Id(Long actorId);

    // Search movies by title (case-insensitive)
    List<Movie> findByTitleContainingIgnoreCase(String title);

    // Check for duplicates
    boolean existsByTitleIgnoreCaseAndReleaseYearAndDuration(String title, Integer releaseYear, Integer duration);
    
    @Query(value = "SELECT * FROM movie ORDER BY RANDOM() LIMIT 1", nativeQuery = true)
Movie findRandomMovie();

}
