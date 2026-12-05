package com.itson.protocolo.dto;

import java.io.Serializable;

/**
 * Lo que un jugador envia al unirse: su nombre, su avatar y las 16 cartas de su
 * tablero, por filas.
 */
public record RegistroDTO(String nombre, String avatar, CartaDTO[] tablero) implements Serializable {
}
