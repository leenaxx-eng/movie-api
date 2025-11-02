package com.example.moviesapi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@Configuration
public class JacksonConfig {

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();

        // Lisa tugi LocalDate jaoks
        mapper.registerModule(new JavaTimeModule());

        // Väldi tühjade väljade kuvamist
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        // Kuvab kuupäevad ISO 8601 formaadis (nt "1974-11-11")
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        return mapper;
    }
}
