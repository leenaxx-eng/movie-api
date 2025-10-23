package com.example.moviesapi.dto;

public record GenreResponse(
    Long id,
    String name,
    long movieCount
) {}
