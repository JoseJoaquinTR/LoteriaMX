package com.itson.servidor.dominio;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Ajustes de la partida (CU1). Un puntaje que no esta en el mapa no se juega.
 */
class Configuracion {

    private static final int MIN_JUGADORES = 2;
    private static final int MAX_JUGADORES = 4;

    private final String dificultad;
    private final int maxJugadores;
    private final Map<TipoJugada, Integer> puntajes;

    private Configuracion(String dificultad, int maxJugadores, Map<TipoJugada, Integer> puntajes) {
        this.dificultad = dificultad;
        this.maxJugadores = maxJugadores;
        this.puntajes = puntajes;
    }

    // Sin anfitrion: sin limite de jugadores y con los puntos de TipoJugada.
    static Configuracion porDefecto(String dificultad) {
        Map<TipoJugada, Integer> puntajes = new EnumMap<>(TipoJugada.class);
        for (TipoJugada tipo : TipoJugada.values()) {
            puntajes.put(tipo, tipo.getPuntos());
        }
        return new Configuracion(dificultad, Integer.MAX_VALUE, puntajes);
    }

    static Configuracion de(String dificultad, int maxJugadores, List<Jugada> jugadas) {
        Map<TipoJugada, Integer> puntajes = new EnumMap<>(TipoJugada.class);
        jugadas.forEach(j -> puntajes.put(j.tipo(), j.puntaje()));
        return new Configuracion(dificultad, maxJugadores, puntajes);
    }

    // Regresa el motivo del error o null.
    String validar() {
        if (dificultad == null || dificultad.isBlank()) {
            return "Elige la dificultad";
        }
        if (maxJugadores < MIN_JUGADORES || maxJugadores > MAX_JUGADORES) {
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

    String getDificultad() {
        return dificultad;
    }

    int getMaxJugadores() {
        return maxJugadores;
    }

    boolean estaActivo(TipoJugada tipo) {
        return puntajes.containsKey(tipo);
    }

    int puntosDe(TipoJugada tipo) {
        return puntajes.get(tipo);
    }
}
