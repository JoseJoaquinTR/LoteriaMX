package com.itson.servidor.dominio;

import java.util.ArrayList;
import java.util.List;

/**
 * Tablero de 4x4 de un jugador, con la carta de cada casilla. Marcar una
 * casilla es transparente para quien lo usa: el tablero se encarga de buscarla.
 */
class Tablero {

    static final int LADO = 4;

    private final List<Casilla> casillas = new ArrayList<>();

    /**
     * @param numerosCartas las 16 cartas del tablero, por filas
     */
    Tablero(int[] numerosCartas) {
        if (numerosCartas == null || numerosCartas.length != LADO * LADO) {
            throw new IllegalArgumentException("El tablero debe tener " + (LADO * LADO) + " cartas");
        }
        for (int fila = 0; fila < LADO; fila++) {
            for (int columna = 0; columna < LADO; columna++) {
                int numero = numerosCartas[fila * LADO + columna];
                if (!CatalogoCartas.existe(numero)) {
                    throw new IllegalArgumentException("No existe la carta " + numero);
                }
                casillas.add(new Casilla(fila, columna, CatalogoCartas.carta(numero)));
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

    /**
     * Las cartas del tablero, por filas.
     */
    List<Carta> getCartas() {
        List<Carta> cartas = new ArrayList<>();
        for (Casilla casilla : casillas) {
            cartas.add(casilla.getCarta());
        }
        return cartas;
    }
}
