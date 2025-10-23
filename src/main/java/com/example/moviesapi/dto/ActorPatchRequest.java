package com.example.moviesapi.dto;

import java.time.LocalDate;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

public record ActorPatchRequest(
    @Nullable @Size(min = 2, max = 100) String name,
    @Nullable @Past LocalDate birthDate
) {}
