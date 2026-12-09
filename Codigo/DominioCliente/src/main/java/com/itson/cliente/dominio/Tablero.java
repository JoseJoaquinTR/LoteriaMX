package com.itson.cliente.dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Tablero de 4x4. Marcar una casilla es transparente para quien lo usa: el
 * tablero la busca, valida contra el historial y la marca.
 */
class Tablero {

    static final int LADO = 4;

    private final List<Casilla> casillas;

    Tablero(List<Casilla> casillas) {
        if (casillas.size() != LADO * LADO) {
            throw new IllegalArgumentException("El tablero debe tener " + (LADO * LADO) + " casillas");
        }
        this.casillas = new ArrayList<>(casillas);
    }

    /**
     * Arma un tablero con cartas al azar, sin repetir.
     */
    static Tablero aleatorio() {
        List<Integer> numeros = new ArrayList<>();
        for (int n = 1; n <= CatalogoCartas.NOMBRES.length; n++) {
            numeros.add(n);
        }
        Collections.shuffle(numeros);
        List<Casilla> casillas = new ArrayList<>();
        for (int fila = 0; fila < LADO; fila++) {
            for (int columna = 0; columna < LADO; columna++) {
                int numero = numeros.get(fila * LADO + columna);
                casillas.add(new Casilla(fila, columna, new Carta(numero, CatalogoCartas.NOMBRES[numero - 1], null)));
            }
        }
        return new Tablero(casillas);
    }

    static boolean esValido(int[] numerosCartas) {
        if (numerosCartas == null || numerosCartas.length != LADO * LADO) {
            return false;
        }
        Set<Integer> vistas = new HashSet<>();
        for (int numero : numerosCartas) {
            if (numero < 1 || numero > CatalogoCartas.NOMBRES.length || !vistas.add(numero)) {
                return false;
            }
        }
        return true;
    }

    static Tablero deNumeros(int[] numerosCartas) {
        if (!esValido(numerosCartas)) {
            throw new IllegalArgumentException("Tablero invalido");
        }
        List<Casilla> casillas = new ArrayList<>();
        for (int fila = 0; fila < LADO; fila++) {
            for (int columna = 0; columna < LADO; columna++) {
                int numero = numerosCartas[fila * LADO + columna];
                casillas.add(new Casilla(fila, columna, new Carta(numero, CatalogoCartas.NOMBRES[numero - 1], null)));
            }
        }
        return new Tablero(casillas);
    }

    boolean marcarCasilla(int fila, int columna, HistorialCartas historial) {
        Casilla casilla = buscarCasilla(fila, columna);
        if (casilla == null || !casilla.puedeMarcarse(historial)) {
            return false;
        }
        casilla.marcar();
        return true;
    }

    boolean estaMarcada(int fila, int columna) {
        Casilla casilla = buscarCasilla(fila, columna);
        return casilla != null && casilla.estaMarcada();
    }

    boolean todasMarcadas(int[][] posiciones) {
        for (int[] p : posiciones) {
            if (!estaMarcada(p[0], p[1])) {
                return false;
            }
        }
        return true;
    }

    List<Casilla> getCasillas() {
        return Collections.unmodifiableList(casillas);
    }

    private Casilla buscarCasilla(int fila, int columna) {
        for (Casilla casilla : casillas) {
            if (casilla.esLaPosicion(fila, columna)) {
                return casilla;
            }
        }
        return null;
    }
}
