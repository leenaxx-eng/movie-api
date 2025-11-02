package com.example.moviesapi.model;

import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "genres")
public class Genre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Size(min = 2, max = 100)
    private String name;

    @ManyToMany(mappedBy = "genres")
    @JsonIgnoreProperties("genres") // ⛔ väldib lõputut tsüklit JSON-is
    private final Set<Movie> movies = new HashSet<>();

    // --- Constructors ---
    public Genre() {}

    public Genre(String name) {
        this.name = name;
    }

    // --- Getters and Setters ---
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Set<Movie> getMovies() {
        return movies;
    }

    // Kui tahad muuta kogu kogumit, siis puhasta ja lisa uuesti
    public void setMovies(Set<Movie> movies) {
        this.movies.clear();
        if (movies != null) {
            this.movies.addAll(movies);
        }
    }
}
