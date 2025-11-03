package com.example.moviesapi.dto;

import java.time.LocalDate;

public record ActorResponse(
        Long id,
        String name,
        LocalDate birthDate,
        long movieCount
) {}
