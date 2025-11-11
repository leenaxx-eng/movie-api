package com.example.moviesapi.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

public record ActorCreateRequest(

    @NotBlank(message = "Name is required")
    String name,

    @NotNull(message = "Birth date is required")
    @PastOrPresent(message = "Birth date must be today or in the past")
    LocalDate birthDate
) {}
