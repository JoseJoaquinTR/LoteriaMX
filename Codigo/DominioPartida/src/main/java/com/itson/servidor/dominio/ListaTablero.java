package com.itson.servidor.dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

class ListaTablero {

    static final int TOTAL = 54;
    private static final long SEMILLA = 54L;

    private final List<Tablero> tableros = new ArrayList<>();

    ListaTablero() {
        Random azar = new Random(SEMILLA);
        for (int id = 1; id <= TOTAL; id++) {
            List<Integer> numeros = new ArrayList<>();
            for (int n = 1; n <= CatalogoCartas.NOMBRES.length; n++) {
                numeros.add(n);
            }
            Collections.shuffle(numeros, azar);
            int[] cartas = new int[Tablero.LADO * Tablero.LADO];
            for (int i = 0; i < cartas.length; i++) {
                cartas[i] = numeros.get(i);
            }
            tableros.add(new Tablero(id, cartas));
        }
    }

    List<Tablero> obtenerTablerosDisponibles() {
        List<Tablero> disponibles = new ArrayList<>();
        for (Tablero tablero : tableros) {
            if (tablero.estaDisponible()) {
                disponibles.add(tablero);
            }
        }
        return disponibles;
    }

    Tablero buscarTablero(int numero) {
        for (Tablero tablero : tableros) {
            if (tablero.getIdTablero() == numero) {
                return tablero;
            }
        }
        return null;
    }
}
