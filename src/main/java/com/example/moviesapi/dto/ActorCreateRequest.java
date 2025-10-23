package com.example.moviesapi.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

public record ActorCreateRequest(
    @NotNull @Size(min = 2, max = 100) String name,
    @NotNull @Past LocalDate birthDate
) {}
