package com.itson.servidor.dominio;

import java.util.List;

/**
 * Como termino la partida: quien gano y la tabla de posiciones ordenada.
 */
public record ResultadoPartida(int idGanador, List<Posicion> posiciones) {

    public ResultadoPartida {
        posiciones = List.copyOf(posiciones);
    }
}
