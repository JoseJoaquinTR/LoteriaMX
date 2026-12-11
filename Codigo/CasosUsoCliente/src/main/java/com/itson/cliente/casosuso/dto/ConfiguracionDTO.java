package com.itson.cliente.casosuso.dto;

import java.util.Map;

// Ajustes que elige el anfitrion; un puntaje que no esta en el mapa no se juega.
public record ConfiguracionDTO(NivelDTO dificultad, int numJugadores, Map<TipoJugadaDTO, Integer> puntajes) {

    public ConfiguracionDTO {
        puntajes = Map.copyOf(puntajes);
    }
}
