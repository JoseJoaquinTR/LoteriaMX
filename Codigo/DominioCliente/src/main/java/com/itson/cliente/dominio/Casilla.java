package com.itson.cliente.dominio;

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

    /**
     * Una casilla se puede marcar si aun no esta marcada y su carta ya se grito.
     */
    boolean puedeMarcarse(HistorialCartas historial) {
        return !marcada && historial.contiene(carta);
    }

    void marcar() {
        marcada = true;
    }

    boolean estaMarcada() {
        return marcada;
    }

    int getFila() {
        return fila;
    }

    int getColumna() {
        return columna;
    }

    Carta getCarta() {
        return carta;
    }
}
