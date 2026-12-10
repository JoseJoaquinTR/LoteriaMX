package com.itson.servidor.dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Raiz del agregado. Solo hay una partida por servidor, por eso no tiene id; y
 * no hay turnos, todos los jugadores marcan a la vez.
 *
 */
class Partida implements IPartida {

    private static final Comparator<Jugador> POR_POSICION = Comparator
            .comparingInt(Jugador::getPuntaje).reversed()
            .thenComparingLong(Jugador::getMomentoUltimoPunto)
            .thenComparingInt(Jugador::getOrdenRegistro);
    private static final int SIN_SOLICITUD = -1;

    private final String dificultad;
    private final ListaTablero listaTablero = new ListaTablero();
    private final Mazo mazo = new Mazo();
    private final HistorialCartas historial = new HistorialCartas();
    private final List<Jugador> jugadores = new ArrayList<>();
    private final List<Integer> ordenTurnos = new ArrayList<>();
    private final Set<TipoJugada> puntajesReclamados = EnumSet.noneOf(TipoJugada.class);
    private EstadoPartida estado = EstadoPartida.ESPERA;
    private Jugador ganador;
    private int idSolicitante = SIN_SOLICITUD;
    // Una vez que todos aceptan ya no se puede volver a solicitar
    private boolean solicitudAceptada;
    private int siguienteRegistro;
    private long siguienteMomento;

    Partida() {
        this("BASICO");
    }

    Partida(String dificultad) {
        this.dificultad = dificultad;
    }

    @Override
    public synchronized void registrarJugador(int id, String nombre, String avatar, int[] numerosCartas) {
        boolean sinTablero = numerosCartas == null || numerosCartas.length == 0;
        Tablero tablero = null;
        if (!sinTablero) {
            tablero = new Tablero(numerosCartas);
        }
        jugadores.removeIf(j -> j.getId() == id);
        jugadores.add(new Jugador(id, nombre, avatar, tablero, siguienteRegistro++));
    }

    @Override
    public synchronized List<TableroInfo> obtenerTablerosDisponibles() {
        List<TableroInfo> disponibles = new ArrayList<>();
        for (Tablero tablero : listaTablero.obtenerTablerosDisponibles()) {
            disponibles.add(tablero.aInfo());
        }
        return disponibles;
    }

    @Override
    public synchronized boolean asignarTablero(int idJugador, int numero) {
        Jugador jugador = buscarJugador(idJugador);
        Tablero tablero = listaTablero.buscarTablero(numero);
        if (jugador == null || tablero == null || jugador.tieneTablero() || !tablero.estaDisponible()) {
            return false;
        }
        tablero.marcarNoDisponible();
        jugador.asignarTablero(tablero);
        return true;
    }

    @Override
    public synchronized boolean todosTienenTablero() {
        return !jugadores.isEmpty() && jugadores.stream().allMatch(Jugador::tieneTablero);
    }

    @Override
    public synchronized void barajar() {
        mazo.barajar();
    }

    @Override
    public synchronized void definirOrdenTurnos() {
        ordenTurnos.clear();
        jugadores.forEach(j -> ordenTurnos.add(j.getId()));
        Collections.shuffle(ordenTurnos);
    }

    @Override
    public synchronized void iniciar() {
        if (estado == EstadoPartida.ESPERA) {
            estado = EstadoPartida.CURSO;
        }
    }

    @Override
    public synchronized boolean puedeSolicitarInicio() {
        int n = jugadores.size();
        return estado == EstadoPartida.ESPERA && n >= 2 && n <= 3 && idSolicitante == SIN_SOLICITUD && !solicitudAceptada;
    }

    @Override
    public synchronized void registrarSolicitud(int idJugador) {
        idSolicitante = idJugador;
        jugadores.forEach(Jugador::reiniciarAceptacion);
        registrarAceptacion(idJugador);
    }

    @Override
    public synchronized void registrarAceptacion(int idJugador) {
        Jugador jugador = buscarJugador(idJugador);
        if (jugador != null) {
            jugador.aceptar();
        }
        if (todosAceptaron()) {
            solicitudAceptada = true;
        }
    }

    @Override
    public synchronized int getNumAceptados() {
        return (int) jugadores.stream().filter(Jugador::haAceptado).count();
    }

    @Override
    public synchronized boolean todosAceptaron() {
        return !jugadores.isEmpty() && jugadores.stream().allMatch(Jugador::haAceptado);
    }

    @Override
    public synchronized void terminarSolicitud() {
        idSolicitante = SIN_SOLICITUD;
        jugadores.forEach(Jugador::reiniciarAceptacion);
    }

    @Override
    public synchronized Carta gritarCarta() {
        if (estado == EstadoPartida.FINALIZADA) {
            return null;
        }
        Carta carta = mazo.sacarCarta();
        if (carta == null) {
            terminar(ordenarJugadores().stream().findFirst().orElse(null));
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
    public synchronized boolean registrarJugada(int idJugador, TipoJugada tipo) {
        Jugador jugador = buscarJugador(idJugador);
        if (jugador == null || estado != EstadoPartida.CURSO || puntajesReclamados.contains(tipo)) {
            return false;
        }
        puntajesReclamados.add(tipo);
        jugador.sumarPuntaje(tipo.getPuntos(), siguienteMomento++);
        if (tipo == TipoJugada.LLENA) {
            terminar(jugador);
        }
        return true;
    }

    @Override
    public synchronized boolean estaTerminada() {
        return estado == EstadoPartida.FINALIZADA;
    }

    @Override
    public synchronized List<JugadorInfo> obtenerJugadores() {
        List<JugadorInfo> info = new ArrayList<>();
        for (Jugador jugador : jugadores) {
            info.add(jugador.aInfo());
        }
        return info;
    }

    @Override
    public synchronized ResultadoPartida getResultado() {
        List<Posicion> posiciones = new ArrayList<>();
        int lugar = 1;
        for (Jugador jugador : ordenarJugadores()) {
            posiciones.add(new Posicion(lugar++, jugador.getId(), jugador.getNombre(), jugador.getAvatar(), jugador.getPuntaje()));
        }
        int idGanador = ganador == null ? -1 : ganador.getId();
        return new ResultadoPartida(idGanador, posiciones);
    }

    @Override
    public synchronized int getNumJugadores() {
        return jugadores.size();
    }

    String getDificultad() {
        return dificultad;
    }

    @Override
    public synchronized EstadoPartida getEstado() {
        return estado;
    }

    private void terminar(Jugador ganador) {
        this.ganador = ganador;
        estado = EstadoPartida.FINALIZADA;
    }

    private List<Jugador> ordenarJugadores() {
        List<Jugador> ordenados = new ArrayList<>(jugadores);
        ordenados.sort(POR_POSICION);
        return ordenados;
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
