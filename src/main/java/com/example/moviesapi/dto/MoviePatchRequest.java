package com.example.moviesapi.dto;

import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record MoviePatchRequest(
    @Size(min = 1, max = 200, message = "Title must be 1–200 characters")
    String title,

    @Min(value = 1888, message = "Release year must be >= 1888")
    Integer releaseYear,

    @Min(value = 1, message = "Duration must be >= 1 minute")
    Integer duration,

    // null → don't change
    // [] → clear all
    List<Long> genreIds,

    // null → don't change
    // [] → clear all
    List<Long> actorIds
) {}
