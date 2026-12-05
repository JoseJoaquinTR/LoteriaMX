package com.itson.servidor.dominio;

class Jugador {

    private final int id;
    private final String nombre;
    private final String avatar;
    private final String ip;
    private final int puerto;
    private final Tablero tablero = new Tablero();
    private int puntaje;

    Jugador(int id, String nombre, String avatar, String ip, int puerto) {
        this.id = id;
        this.nombre = nombre;
        this.avatar = avatar;
        this.ip = ip;
        this.puerto = puerto;
    }

    void marcarCasilla(int fila, int columna) {
        tablero.marcarCasilla(fila, columna);
    }

    void sumarPuntaje(int puntos) {
        puntaje += puntos;
    }

    Destinatario getDestinatario() {
        return new Destinatario(id, ip, puerto);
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
