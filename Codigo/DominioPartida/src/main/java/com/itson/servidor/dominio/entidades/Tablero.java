package com.itson.servidor.dominio.entidades;

import java.util.ArrayList;
import java.util.List;

public class Tablero {

    private final List<Casilla> casillas = new ArrayList<>();

    public Tablero() {
        for (int fila = 0; fila < 4; fila++) {
            for (int columna = 0; columna < 4; columna++) {
                casillas.add(new Casilla(fila, columna));
            }
        }
    }

    public Casilla buscarCasilla(int fila, int columna) {
        for (Casilla casilla : casillas) {
            if (casilla.getFila() == fila && casilla.getColumna() == columna) {
                return casilla;
            }
        }
        return null;
    }
}
