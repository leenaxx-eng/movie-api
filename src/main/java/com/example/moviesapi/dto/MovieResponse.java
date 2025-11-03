package com.example.moviesapi.dto;

import java.util.List;

public record MovieResponse(
        Long id,
        String title,
        int releaseYear,
        int duration,
        List<String> genres,
        List<String> actors
) {}
