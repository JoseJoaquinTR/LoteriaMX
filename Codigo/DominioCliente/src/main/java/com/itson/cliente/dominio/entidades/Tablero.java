package com.itson.cliente.dominio.entidades;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Tablero implements Serializable {

    private static final int TOTAL_CASILLAS = 16;

    private final List<Casilla> casillas;

    public Tablero(List<Casilla> casillas) {
        if (casillas.size() != TOTAL_CASILLAS) {
            throw new IllegalArgumentException("El tablero debe tener " + TOTAL_CASILLAS + " casillas");
        }
        this.casillas = new ArrayList<>(casillas);
    }

    public Casilla buscarCasilla(int fila, int columna) {
        for (Casilla casilla : casillas) {
            if (casilla.getFila() == fila && casilla.getColumna() == columna) {
                return casilla;
            }
        }
        return null;
    }

    public void marcarCasilla(Casilla casilla) {
        buscarCasilla(casilla.getFila(), casilla.getColumna()).marcar();
    }

    public List<Casilla> getCasillas() {
        return Collections.unmodifiableList(casillas);
    }
}
