package com.example.moviesapi.dto;

import java.time.LocalDate;
import java.util.List;

public record ActorResponse(
    Long id,
    String name,
    LocalDate birthDate,
    List<String> movies
) {}
