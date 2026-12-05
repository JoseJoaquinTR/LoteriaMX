package com.itson.cliente.casosuso.dto;

import java.util.List;

/**
 * Como termino la partida: quien gano y la tabla de posiciones, ya ordenada.
 */
public record ResultadoPartidaDTO(int idGanador, List<PosicionJuegoDTO> posiciones) {

    public ResultadoPartidaDTO {
        posiciones = List.copyOf(posiciones);
    }

    public PosicionJuegoDTO getGanador() {
        for (PosicionJuegoDTO posicion : posiciones) {
            if (posicion.idJugador() == idGanador) {
                return posicion;
            }
        }
        return null;
    }
}
