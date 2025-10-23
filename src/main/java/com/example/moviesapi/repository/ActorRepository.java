package com.example.moviesapi.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.moviesapi.model.Actor;

@Repository
public interface ActorRepository extends JpaRepository<Actor, Long> {

    // Otsi näitlejaid nime järgi (case-insensitive, osaline vaste)
    List<Actor> findByNameContainingIgnoreCase(String name);
}
