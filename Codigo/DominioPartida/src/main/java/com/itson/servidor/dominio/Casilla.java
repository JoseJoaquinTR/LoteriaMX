package com.itson.servidor.dominio;

class Casilla {

    private final int fila;
    private final int columna;
    private boolean marcada;

    Casilla(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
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
}
