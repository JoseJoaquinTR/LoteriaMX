package com.itson.servidor.dominio;

import java.util.ArrayList;
import java.util.List;

/**
 * Raiz del agregado. Solo hay una partida por servidor, por eso no tiene id; y
 * no hay turnos, todos los jugadores marcan a la vez. El jugador solo guarda su
 * puntaje: el tipo de jugada lo conoce la partida, que termina cuando alguien
 * reclama LLENA o cuando se acaba el mazo.
 */
class Partida implements IPartida {

    private static final int PUNTOS_POR_JUGADA = 1;

    private final String dificultad;
    private final Mazo mazo = new Mazo();
    private final HistorialCartas historial = new HistorialCartas();
    private final List<Jugador> jugadores = new ArrayList<>();
    private EstadoPartida estado = EstadoPartida.ESPERA;

    Partida() {
        this("BASICO");
    }

    Partida(String dificultad) {
        this.dificultad = dificultad;
    }

    @Override
    public synchronized void registrarJugador(int id, String nombre, String avatar, String ip, int puerto) {
        jugadores.removeIf(j -> j.getId() == id);
        jugadores.add(new Jugador(id, nombre, avatar, ip, puerto));
        if (estado == EstadoPartida.ESPERA) {
            estado = EstadoPartida.CURSO;
        }
    }

    @Override
    public synchronized Carta gritarCarta() {
        Carta carta = mazo.sacarCarta();
        if (carta == null) {
            finalizar();
            return null;
        }
        historial.agregarCarta(carta);
        return carta;
    }

    @Override
    public synchronized void registrarMarca(int idJugador, int fila, int columna) {
        Jugador jugador = buscarJugador(idJugador);
        if (jugador != null) {
            jugador.marcarCasilla(fila, columna);
        }
    }

    @Override
    public synchronized void registrarJugada(int idJugador, TipoJugada tipo) {
        Jugador jugador = buscarJugador(idJugador);
        if (jugador != null) {
            jugador.sumarPuntaje(PUNTOS_POR_JUGADA);
            if (tipo == TipoJugada.LLENA) {
                finalizar();
            }
        }
    }

    @Override
    public synchronized List<Destinatario> getDestinatarios(int idExcluido) {
        List<Destinatario> destinatarios = new ArrayList<>();
        for (Jugador jugador : jugadores) {
            if (jugador.getId() != idExcluido) {
                destinatarios.add(jugador.getDestinatario());
            }
        }
        return destinatarios;
    }

    @Override
    public synchronized boolean hayJugadores() {
        return !jugadores.isEmpty();
    }

    synchronized int getNumJugadores() {
        return jugadores.size();
    }

    String getDificultad() {
        return dificultad;
    }

    @Override
    public synchronized EstadoPartida getEstado() {
        return estado;
    }

    private void finalizar() {
        estado = EstadoPartida.FINALIZADA;
    }

    private Jugador buscarJugador(int idJugador) {
        for (Jugador jugador : jugadores) {
            if (jugador.getId() == idJugador) {
                return jugador;
            }
        }
        return null;
    }
}
