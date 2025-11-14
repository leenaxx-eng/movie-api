package com.example.moviesapi.config;

import java.time.LocalDate;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class LocalDateStringConverter implements AttributeConverter<LocalDate, String> {

    @Override
    public String convertToDatabaseColumn(LocalDate attribute) {
        // Convert LocalDate to database-friendly String format: "YYYY-MM-DD"
        return attribute != null ? attribute.toString() : null;
    }

    @Override
    public LocalDate convertToEntityAttribute(String dbData) {
        // Convert database String to LocalDate
        return (dbData != null && !dbData.isBlank()) ? LocalDate.parse(dbData) : null;
    }
}
