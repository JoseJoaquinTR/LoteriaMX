package com.itson.protocolo.dto;

import java.io.Serializable;

/**
 * Configuracion que elige el anfitrion (CU1). Usa un arreglo porque el
 * traductor solo acepta clases del protocolo y de java.lang.
 */
public record ConfiguracionPartidaDTO(String dificultad, int maxJugadores, PuntajeDTO[] puntajes) implements Serializable {
}
