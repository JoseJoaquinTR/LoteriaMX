package com.itson.protocolo.dto;

import java.io.Serializable;

// Un puntaje activo de la partida y cuanto vale (CU1).
public record PuntajeDTO(TipoPuntaje tipo, int valor) implements Serializable {
}
