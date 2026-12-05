package com.itson.servidor.dominio;

class Jugador {

    private final int id;
    private final String nombre;
    private final String avatar;
    private final Tablero tablero = new Tablero();
    private int puntaje;

    Jugador(int id, String nombre, String avatar) {
        this.id = id;
        this.nombre = nombre;
        this.avatar = avatar;
    }

    void marcarCasilla(int fila, int columna) {
        tablero.marcarCasilla(fila, columna);
    }

    void sumarPuntaje(int puntos) {
        puntaje += puntos;
    }

    int getId() {
        return id;
    }

    String getNombre() {
        return nombre;
    }

    String getAvatar() {
        return avatar;
    }

    int getPuntaje() {
        return puntaje;
    }
}
