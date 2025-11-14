package com.example.moviesapi.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.moviesapi.model.Actor;

@Repository
public interface ActorRepository extends JpaRepository<Actor, Long> {

    // Search actors by name (case-insensitive, partial match)
    List<Actor> findByNameContainingIgnoreCase(String name);
}
