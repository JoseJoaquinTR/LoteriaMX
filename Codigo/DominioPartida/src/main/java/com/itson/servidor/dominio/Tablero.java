package com.itson.servidor.dominio;

import java.util.ArrayList;
import java.util.List;

/**
 * Tablero de 4x4 de un jugador. Marcar una casilla es transparente para quien
 * lo usa: el tablero se encarga de buscarla.
 */
class Tablero {

    private static final int LADO = 4;

    private final List<Casilla> casillas = new ArrayList<>();

    Tablero() {
        for (int fila = 0; fila < LADO; fila++) {
            for (int columna = 0; columna < LADO; columna++) {
                casillas.add(new Casilla(fila, columna));
            }
        }
    }

    void marcarCasilla(int fila, int columna) {
        for (Casilla casilla : casillas) {
            if (casilla.esLaPosicion(fila, columna)) {
                casilla.marcar();
                return;
            }
        }
    }
}
