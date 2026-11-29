package com.itson.cliente.casosuso.dto;

import java.util.List;

public record JugadorJuegoDTO(int id, String nombre, String avatar, List<CasillaJuegoDTO> casillas) {

    public CasillaJuegoDTO buscarCasilla(int fila, int columna) {
        for (CasillaJuegoDTO casilla : casillas) {
            if (casilla.fila() == fila && casilla.columna() == columna) {
                return casilla;
            }
        }
        return null;
    }
}
