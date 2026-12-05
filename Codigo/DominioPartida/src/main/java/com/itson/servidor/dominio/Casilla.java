package com.itson.servidor.dominio;

class Casilla {

    private final int fila;
    private final int columna;
    private final Carta carta;
    private boolean marcada;

    Casilla(int fila, int columna, Carta carta) {
        this.fila = fila;
        this.columna = columna;
        this.carta = carta;
    }

    boolean esLaPosicion(int fila, int columna) {
        return this.fila == fila && this.columna == columna;
    }

    void marcar() {
        marcada = true;
    }

    boolean isMarcada() {
        return marcada;
    }

    Carta getCarta() {
        return carta;
    }
}
