package com.itson.protocolo.dto;

import java.io.Serializable;

/**
 * Un jugador de la partida con las 16 cartas de su tablero, por filas.
 */
public record JugadorPartidaDTO(int id, String nombre, String avatar, CartaDTO[] tablero) implements Serializable {
}
