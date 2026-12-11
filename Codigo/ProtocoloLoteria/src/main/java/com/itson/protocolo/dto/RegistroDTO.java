package com.itson.protocolo.dto;

import java.io.Serializable;

/**
 * Lo que un jugador envia al unirse: su nombre, su avatar, las 16 cartas de su
 * tablero por filas y el puerto donde escucha (CU1).
 */
public record RegistroDTO(String nombre, String avatar, CartaDTO[] tablero, int puerto) implements Serializable {

    public RegistroDTO(String nombre, String avatar, CartaDTO[] tablero) {
        this(nombre, avatar, tablero, 0);
    }
}
