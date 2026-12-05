package com.itson.cliente.dominio;

import java.util.EnumMap;
import java.util.Map;

/**
 * Las cuatro jugadas que un jugador puede reclamar. Decide si un reclamo es
 * valido y lo registra.
 */
class Puntaje {

    private final Map<TipoJugada, Jugada> jugadas = new EnumMap<>(TipoJugada.class);

    Puntaje() {
        for (TipoJugada tipo : TipoJugada.values()) {
            jugadas.put(tipo, new Jugada(tipo));
        }
    }

    ResultadoJugada reclamarJugada(TipoJugada tipo, Tablero tablero) {
        Jugada jugada = jugadas.get(tipo);
        if (!jugada.isDisponible()) {
            return ResultadoJugada.NO_DISPONIBLE;
        }
        if (!jugada.validarJugada(tablero)) {
            return ResultadoJugada.NO_VALIDA;
        }
        jugada.marcarJugada();
        return ResultadoJugada.VALIDA;
    }

    /**
     * Otro jugador gano este puntaje: ya no esta disponible para este jugador.
     */
    void bloquearJugada(TipoJugada tipo) {
        jugadas.get(tipo).marcarJugada();
    }
}
