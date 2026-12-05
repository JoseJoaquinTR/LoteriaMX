package com.itson.protocolo.dto;

import java.io.Serializable;

/**
 * Resultado de la partida: quien gano y la tabla de posiciones ya ordenada.
 */
public record FinPartidaDTO(int idGanador, PosicionDTO[] posiciones) implements Serializable {
}
