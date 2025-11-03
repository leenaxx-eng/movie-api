package com.example.moviesapi.dto;

import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MovieCreateRequest(
    @NotNull @Size(min = 1, max = 200) String title,
    @NotNull @Min(1888) int releaseYear,
    @NotNull @Min(1) int duration,

    @NotNull @Size(min = 1, message = "Movie must have at least 1 genre")
    List<Long> genreIds,

    @NotNull @Size(min = 1, message = "Movie must have at least 1 actor")
    List<Long> actorIds
) {}
