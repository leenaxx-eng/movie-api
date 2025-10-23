package com.example.moviesapi.dto;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Size;

public record GenrePatchRequest(
    @Nullable
    @Size(min = 2, max = 100)
    String name
) {}
