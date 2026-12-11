package com.itson.cliente.dominio;

import java.util.Map;

/**
 * Reglas que debe cumplir la configuracion de una partida (CU1). El servidor
 * las vuelve a revisar, porque es quien decide.
 */
final class Partida {

    private static final int MIN_JUGADORES = 2;
    private static final int MAX_JUGADORES = 4;

    private Partida() {
    }

    static String validarConfiguracion(int numJugadores, Map<TipoJugada, Integer> puntajes) {
        if (numJugadores < MIN_JUGADORES || numJugadores > MAX_JUGADORES) {
            return "La partida es de " + MIN_JUGADORES + " a " + MAX_JUGADORES + " jugadores";
        }
        Integer llena = puntajes.get(TipoJugada.LLENA);
        if (llena == null) {
            return "La Llena es obligatoria";
        }
        if (puntajes.values().stream().anyMatch(valor -> valor <= 0)) {
            return "Los puntajes deben ser mayores a cero";
        }
        int demas = puntajes.values().stream().mapToInt(Integer::intValue).sum() - llena;
        if (llena <= demas) {
            return "La Llena debe valer más que los demás juntos";
        }
        return null;
    }
}
