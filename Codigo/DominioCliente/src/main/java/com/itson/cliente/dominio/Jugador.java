package com.itson.cliente.dominio;

import java.util.ArrayList;
import java.util.List;

class Jugador {

    private final int id;
    private final String nombre;
    private final String avatar;
    private Tablero tablero;
    private final Puntaje puntaje;

    Jugador(int id, String nombre, String avatar, Tablero tablero, Puntaje puntaje) {
        this.id = id;
        this.nombre = nombre;
        this.avatar = avatar;
        this.tablero = tablero;
        this.puntaje = puntaje;
    }

    // Registrarse como jugador (CU1): regresa el motivo del error o null.
    static String validarDatos(String nombre, String avatar) {
        if (nombre == null || nombre.isBlank()) {
            return "Escribe tu nombre";
        }
        if (nombre.strip().length() > 15) {
            return "El nombre admite hasta 15 letras";
        }
        if (avatar == null) {
            return "Elige un avatar";
        }
        return null;
    }

    static Jugador crear(int id, String nombre, String avatar) {
        return new Jugador(id, nombre, avatar, Tablero.aleatorio(), new Puntaje());
    }

    void asignarTablero(Tablero tablero) {
        this.tablero = tablero;
    }

    boolean marcarCasilla(int fila, int columna, HistorialCartas historial) {
        return tablero.marcarCasilla(fila, columna, historial);
    }

    ResultadoJugada reclamarJugada(TipoJugada tipo) {
        return puntaje.reclamarJugada(tipo, tablero);
    }

    void registrarJugadaDeOtro(TipoJugada tipo) {
        puntaje.bloquearJugada(tipo);
    }

    JugadorInfo aInfo() {
        List<CasillaInfo> casillas = new ArrayList<>();
        for (Casilla casilla : tablero.getCasillas()) {
            Carta carta = casilla.getCarta();
            casillas.add(new CasillaInfo(casilla.getFila(), casilla.getColumna(),
                    carta.getNumero(), carta.getNombre(), carta.getImagen()));
        }
        return new JugadorInfo(id, nombre, avatar, casillas);
    }
}
