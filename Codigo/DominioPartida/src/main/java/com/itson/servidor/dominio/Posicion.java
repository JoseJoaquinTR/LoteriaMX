package com.itson.servidor.dominio;

/**
 * Un lugar de la tabla de posiciones.
 */
public record Posicion(int lugar, int idJugador, String nombre, String avatar, int puntos) {
}
