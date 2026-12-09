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
    private final int idTablero;
    private boolean disponible = true;

    /**
     * @param numerosCartas las 16 cartas del tablero, por filas
     */
    Tablero(int[] numerosCartas) {
        this(0, numerosCartas);
    }

    Tablero(int idTablero, int[] numerosCartas) {
        this.idTablero = idTablero;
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

    boolean estaDisponible() {
        return disponible;
    }

    void marcarNoDisponible() {
        disponible = false;
    }

    int getIdTablero() {
        return idTablero;
    }

    void marcarCasilla(int fila, int columna) {
        for (Casilla casilla : casillas) {
            if (casilla.esLaPosicion(fila, columna)) {
                casilla.marcar();
                return;
            }
        }
    }

    TableroInfo aInfo() {
        List<Integer> numeros = new ArrayList<>();
        for (Carta carta : getCartas()) {
            numeros.add(carta.getNumero());
        }
        return new TableroInfo(idTablero, numeros);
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
