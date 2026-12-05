package com.itson.cliente.dominio;

/**
 * Copia de solo lectura de una casilla con la carta que le toco.
 */
public record CasillaInfo(int fila, int columna, int numeroCarta, String nombreCarta, String imagenCarta) {
}
