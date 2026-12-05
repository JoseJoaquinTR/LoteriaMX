package com.itson.cliente.casosuso.dto;

/**
 * Un lugar de la tabla de posiciones, como lo muestra la vista.
 */
public record PosicionJuegoDTO(int lugar, int idJugador, String nombre, String avatar, int puntos) {
}
