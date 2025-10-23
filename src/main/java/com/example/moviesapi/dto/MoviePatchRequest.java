package com.example.moviesapi.dto;

import java.util.List;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record MoviePatchRequest(
    @Nullable @Size(min = 1, max = 200) String title,
    @Nullable @Min(1888) Integer releaseYear,
    @Nullable @Min(1) Integer duration,
    @Nullable List<Long> genreIds,
    @Nullable List<Long> actorIds
) {}
