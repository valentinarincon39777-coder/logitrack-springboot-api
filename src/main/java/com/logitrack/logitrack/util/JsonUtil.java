package com.logitrack.logitrack.util;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class JsonUtil {

    private final ObjectMapper objectMapper;

    // Convierte un objeto a formato JSON.
    public String convertir(Object objeto) {

        return objectMapper.writeValueAsString(objeto);
    }
}