package com.itson.protocolo.dto;

import java.io.Serializable;

/**
 * Jugadores con los que empieza el juego. Se envia a todos al iniciar.
 */
public record InicioJuegoDTO(JugadorPartidaDTO[] jugadores) implements Serializable {
}
