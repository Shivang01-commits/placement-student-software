package com.academic.erp.placement.config;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig {

    // Register Jackson's ObjectMapper for JSON serialization.
    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}
