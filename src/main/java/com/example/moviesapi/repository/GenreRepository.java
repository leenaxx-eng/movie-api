package com.example.moviesapi.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.moviesapi.model.Genre;

@Repository
public interface GenreRepository extends JpaRepository<Genre, Long> {

    // Otsi žanre nime järgi, ignoreerides suuri ja väikesi tähti
    List<Genre> findByNameContainingIgnoreCase(String name);
}
