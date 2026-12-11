package com.itson.servidor.dominio;

import java.util.List;

class Jugador {

    private final int id;
    private final String nombre;
    private final String avatar;
    private Tablero tablero;
    private final int ordenRegistro;
    private int puntaje;
    private long momentoUltimoPunto = Long.MAX_VALUE;
    private boolean acepto;

    Jugador(int id, String nombre, String avatar, Tablero tablero, int ordenRegistro) {
        this.id = id;
        this.nombre = nombre;
        this.avatar = avatar;
        this.tablero = tablero;
        this.ordenRegistro = ordenRegistro;
    }

    // Puerto donde escucha el cliente (CU1)
    private int puerto;

    void setPuerto(int puerto) {
        this.puerto = puerto;
    }

    int getPuerto() {
        return puerto;
    }

    void asignarTablero(Tablero tablero) {
        this.tablero = tablero;
    }

    boolean tieneTablero() {
        return tablero != null;
    }

    void marcarCasilla(int fila, int columna) {
        if (tablero != null) {
            tablero.marcarCasilla(fila, columna);
        }
    }

    /**
     * Suma los puntos y recuerda cuando llego a su puntaje actual: en un empate
     * gana quien llego primero.
     */
    void sumarPuntaje(int puntos, long momento) {
        puntaje += puntos;
        momentoUltimoPunto = momento;
    }

    // Solicitud de inicio (CU3)
    void aceptar() {
        acepto = true;
    }

    boolean haAceptado() {
        return acepto;
    }

    void reiniciarAceptacion() {
        acepto = false;
    }

    JugadorInfo aInfo() {
        List<Carta> cartas = List.of();
        if (tablero != null) {
            cartas = tablero.getCartas();
        }
        return new JugadorInfo(id, nombre, avatar, cartas);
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

    long getMomentoUltimoPunto() {
        return momentoUltimoPunto;
    }

    int getOrdenRegistro() {
        return ordenRegistro;
    }
}
