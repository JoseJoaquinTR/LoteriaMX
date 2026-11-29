package com.itson.servidor.dominio.entidades;

public class Casilla {

    private final int fila;
    private final int columna;
    private boolean marcada;

    public Casilla(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }

    public void marcar() {
        marcada = true;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    public boolean isMarcada() {
        return marcada;
    }
}
