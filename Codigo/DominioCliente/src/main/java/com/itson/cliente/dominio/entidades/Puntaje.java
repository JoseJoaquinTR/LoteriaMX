package com.itson.cliente.dominio.entidades;

import com.itson.cliente.dominio.enums.TipoJugada;
import java.io.Serializable;
import java.util.EnumMap;
import java.util.Map;

public class Puntaje implements Serializable {

    private final Map<TipoJugada, Jugada> jugadas = new EnumMap<>(TipoJugada.class);

    public Puntaje() {
        for (TipoJugada tipo : TipoJugada.values()) {
            jugadas.put(tipo, new Jugada(tipo));
        }
    }

    public Jugada getJugada(TipoJugada tipo) {
        return jugadas.get(tipo);
    }

    public boolean isLlena() {
        return !jugadas.get(TipoJugada.LLENA).isDisponible();
    }

    public boolean isChorro() {
        return !jugadas.get(TipoJugada.CHORRO).isDisponible();
    }

    public boolean isCuatroEsquinas() {
        return !jugadas.get(TipoJugada.CUATRO_ESQUINAS).isDisponible();
    }

    public boolean isCentro() {
        return !jugadas.get(TipoJugada.CENTRO).isDisponible();
    }
}
