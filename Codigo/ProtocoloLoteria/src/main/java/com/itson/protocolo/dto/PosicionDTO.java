package com.itson.protocolo.dto;

import java.io.Serializable;

/**
 * Un lugar de la tabla de posiciones.
 */
public record PosicionDTO(int lugar, int idJugador, String nombre, String avatar, int puntos) implements Serializable {
}
