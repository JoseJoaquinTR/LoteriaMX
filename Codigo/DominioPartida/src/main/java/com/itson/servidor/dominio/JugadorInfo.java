package com.itson.servidor.dominio;

import java.util.List;

/**
 * Copia de solo lectura de un jugador de la partida, con las cartas de su
 * tablero por filas.
 */
public record JugadorInfo(int id, String nombre, String avatar, List<Carta> tablero) {

    public JugadorInfo {
        tablero = List.copyOf(tablero);
    }
}
