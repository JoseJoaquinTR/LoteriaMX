package com.itson.servidor.dominio.entidades;

import com.itson.servidor.dominio.enums.TipoJugada;
import java.util.EnumSet;
import java.util.Set;

public class Jugador {

    private final int id;
    private final String nombre;
    private final String avatar;
    private final String ip;
    private final int puerto;
    private final Tablero tablero = new Tablero();
    private final Set<TipoJugada> jugadasReclamadas = EnumSet.noneOf(TipoJugada.class);
    private int puntajeAcumulado;

    public Jugador(int id, String nombre, String avatar, String ip, int puerto) {
        this.id = id;
        this.nombre = nombre;
        this.avatar = avatar;
        this.ip = ip;
        this.puerto = puerto;
    }

    public void marcarCasilla(int fila, int columna) {
        tablero.buscarCasilla(fila, columna).marcar();
    }

    public void reclamarJugada(TipoJugada tipo) {
        jugadasReclamadas.add(tipo);
    }

    public void sumarPuntaje(int puntos) {
        puntajeAcumulado += puntos;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getAvatar() {
        return avatar;
    }

    public String getIp() {
        return ip;
    }

    public int getPuerto() {
        return puerto;
    }

    public Tablero getTablero() {
        return tablero;
    }

    public Set<TipoJugada> getJugadasReclamadas() {
        return jugadasReclamadas;
    }

    public int getPuntajeAcumulado() {
        return puntajeAcumulado;
    }
}
