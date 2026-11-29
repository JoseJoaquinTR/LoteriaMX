package com.itson.servidor.dominio.entidades;

import com.itson.servidor.dominio.IPartida;
import com.itson.servidor.dominio.enums.EstadoPartida;
import com.itson.servidor.dominio.enums.TipoJugada;
import java.util.ArrayList;
import java.util.List;

public class Partida implements IPartida {

    private static final int PUNTOS_POR_JUGADA = 1;

    private final int idPartida;
    private final String dificultad;
    private final Mazo mazo = new Mazo();
    private final HistorialCartas historial = new HistorialCartas();
    private final List<Jugador> jugadores = new ArrayList<>();
    private final List<String> jugadas = new ArrayList<>();
    private final List<Integer> ordenTurnos = new ArrayList<>();
    private EstadoPartida estado = EstadoPartida.ESPERA;

    public Partida() {
        this(1, "BASICO");
    }

    public Partida(int idPartida, String dificultad) {
        this.idPartida = idPartida;
        this.dificultad = dificultad;
    }

    @Override
    public synchronized Jugador registrarJugador(int id, String nombre, String avatar, String ip, int puerto) {
        jugadores.removeIf(j -> j.getId() == id);
        ordenTurnos.remove(Integer.valueOf(id));
        Jugador jugador = new Jugador(id, nombre, avatar, ip, puerto);
        jugadores.add(jugador);
        ordenTurnos.add(id);
        actualizarEstadoPartida();
        return jugador;
    }

    @Override
    public synchronized void registrarCartaGritada(Carta carta) {
        historial.agregarCarta(carta);
    }

    @Override
    public synchronized void registrarMarca(int idJugador, int fila, int columna) {
        registrarCasillaMarcada(idJugador, fila, columna);
        actualizarEstadoPartida();
    }

    @Override
    public synchronized void registrarMarca(int idJugador, TipoJugada tipo) {
        registrarJugada(idJugador, tipo);
        actualizarPuntaje(idJugador);
        actualizarEstadoPartida();
    }

    private void registrarCasillaMarcada(int idJugador, int fila, int columna) {
        Jugador jugador = buscarJugador(idJugador);
        if (jugador != null) {
            jugador.marcarCasilla(fila, columna);
        }
    }

    private void registrarJugada(int idJugador, TipoJugada tipo) {
        Jugador jugador = buscarJugador(idJugador);
        if (jugador != null) {
            jugador.reclamarJugada(tipo);
            jugadas.add(idJugador + ":" + tipo.name());
        }
    }

    private void actualizarPuntaje(int idJugador) {
        Jugador jugador = buscarJugador(idJugador);
        if (jugador != null) {
            jugador.sumarPuntaje(PUNTOS_POR_JUGADA);
        }
    }

    private void actualizarEstadoPartida() {
        if (jugadores.isEmpty()) {
            estado = EstadoPartida.ESPERA;
            return;
        }
        estado = EstadoPartida.CURSO;
        if (!mazo.hayDisponibles()) {
            estado = EstadoPartida.FINALIZADA;
        }
        for (Jugador jugador : jugadores) {
            if (jugador.getJugadasReclamadas().contains(TipoJugada.LLENA)) {
                estado = EstadoPartida.FINALIZADA;
            }
        }
    }

    private Jugador buscarJugador(int idJugador) {
        for (Jugador jugador : jugadores) {
            if (jugador.getId() == idJugador) {
                return jugador;
            }
        }
        return null;
    }

    @Override
    public Mazo getMazo() {
        return mazo;
    }

    @Override
    public synchronized boolean hayJugadores() {
        return !jugadores.isEmpty();
    }

    @Override
    public synchronized List<Jugador> getJugadores() {
        return new ArrayList<>(jugadores);
    }

    public synchronized int getNumJugadores() {
        return jugadores.size();
    }

    public synchronized EstadoPartida getEstado() {
        return estado;
    }

    public synchronized HistorialCartas getHistorial() {
        return historial;
    }

    public synchronized List<String> getJugadas() {
        return new ArrayList<>(jugadas);
    }

    public synchronized List<Integer> getOrdenTurnos() {
        return new ArrayList<>(ordenTurnos);
    }

    public int getIdPartida() {
        return idPartida;
    }

    public String getDificultad() {
        return dificultad;
    }
}
