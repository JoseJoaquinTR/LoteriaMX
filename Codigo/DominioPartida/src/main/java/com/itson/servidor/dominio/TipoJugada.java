package com.itson.servidor.dominio;

/**
 * Puntajes que se pueden reclamar y cuanto vale cada uno. La Llena siempre vale
 * mas que todos los demas juntos, por eso quien la hace siempre queda primero.
 */
public enum TipoJugada {
    LLENA(1000),
    CHORRO(100),
    CUATRO_ESQUINAS(300),
    CENTRO(300);

    private final int puntos;

    TipoJugada(int puntos) {
        this.puntos = puntos;
    }

    public int getPuntos() {
        return puntos;
    }
}
