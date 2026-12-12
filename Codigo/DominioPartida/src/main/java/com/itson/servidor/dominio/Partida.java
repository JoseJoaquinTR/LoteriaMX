package com.itson.servidor.dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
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

    private static final int SIN_ANFITRION = -1;
    // Con mas jugadores ya no se solicita inicio (CU3)
    private static final int MAX_PARA_SOLICITAR = 3;
    // Con 4 jugadores la partida inicia sola (CU2)
    private static final int INICIO_AUTOMATICO = 4;

    private final Set<Integer> idsSolicitantesPendientes = new HashSet<>();
    // Quienes jugaron la partida anterior y pueden volver sin pedir permiso
    private final Set<Integer> idsPartidaAnterior = new HashSet<>();

    private Configuracion configuracion;
    private int idAnfitrion = SIN_ANFITRION;
    private ListaTablero listaTablero = new ListaTablero();
    private Mazo mazo = new Mazo();
    private HistorialCartas historial = new HistorialCartas();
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
        this.configuracion = Configuracion.porDefecto(dificultad);
    }

    @Override
    public synchronized boolean validarNombreDisponible(String nombre) {
        return nombre != null && !nombre.isBlank()
                && jugadores.stream().noneMatch(j -> j.getNombre().strip().equalsIgnoreCase(nombre.strip()));
    }

    @Override
    public synchronized boolean existeAnfitrion() {
        return idAnfitrion != SIN_ANFITRION;
    }

    @Override
    public synchronized boolean esAnfitrion(int idJugador) {
        return existeAnfitrion() && idAnfitrion == idJugador;
    }

    @Override
    public synchronized boolean registrarAnfitrion(int id, String nombre, String avatar, int puerto) {
        if (existeAnfitrion() || estado != EstadoPartida.ESPERA) {
            return false;
        }
        registrarJugador(id, nombre, avatar, null);
        buscarJugador(id).setPuerto(puerto);
        idAnfitrion = id;
        estado = EstadoPartida.EN_CONFIGURACION;
        return true;
    }

    @Override
    public synchronized String configurarPartida(String dificultad, int maxJugadores, List<Jugada> puntajes) {
        if (estado != EstadoPartida.EN_CONFIGURACION) {
            return "La partida ya no se puede configurar";
        }
        Configuracion nueva = Configuracion.de(dificultad, maxJugadores, puntajes);
        String error = nueva.validar();
        if (error != null) {
            return error;
        }
        if (jugadores.size() > maxJugadores) {
            return "Ya hay " + jugadores.size() + " jugadores en la partida";
        }
        configuracion = nueva;
        estado = EstadoPartida.ESPERA;
        return null;
    }

    @Override
    public synchronized boolean hayCupo(int idJugador) {
        return buscarJugador(idJugador) != null || jugadores.size() < configuracion.getMaxJugadores();
    }

    @Override
    public synchronized void registrarJugador(int id, String nombre, String avatar, int[] numerosCartas) {
        if (!hayCupo(id)) {
            return;
        }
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
        return estado == EstadoPartida.ESPERA && n >= 2 && n <= MAX_PARA_SOLICITAR && idSolicitante == SIN_SOLICITUD && !solicitudAceptada;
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
        if (estado != EstadoPartida.CURSO) {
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
        if (jugador == null || estado != EstadoPartida.CURSO || puntajesReclamados.contains(tipo)
                || !configuracion.estaActivo(tipo)) {
            return false;
        }
        puntajesReclamados.add(tipo);
        jugador.sumarPuntaje(configuracion.puntosDe(tipo), siguienteMomento++);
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

    @Override
    public synchronized String getDificultad() {
        return configuracion.getDificultad();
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

    // Solicitar unirse a una partida (CU2)
    @Override
    public synchronized boolean validarDisponibilidad() {
        return existeAnfitrion()
                && !jugadores.isEmpty()
                && getEstado() == EstadoPartida.ESPERA
                && getNumJugadores() < configuracion.getMaxJugadores()
                && idSolicitante == SIN_SOLICITUD
                && !solicitudAceptada;
    }

    @Override
    public synchronized boolean registrarSolicitudIngreso(int idJugador) {
        return validarDisponibilidad()
                && buscarJugador(idJugador) == null
                && idsSolicitantesPendientes.add(idJugador);
    }

    @Override
    public synchronized boolean aceptarSolicitudIngreso(int idJugador) {
        boolean disponible = validarDisponibilidad();
        boolean solicitudPendiente = idsSolicitantesPendientes.remove(idJugador);

        return disponible && solicitudPendiente
                && buscarJugador(idJugador) == null;
    }

    @Override
    public synchronized void rechazarSolicitudIngreso(int idJugador) {
        idsSolicitantesPendientes.remove(idJugador);
    }

    @Override
    public synchronized void agregarJugador(int id, String nombre,
            String avatar, int puerto) {
        if (!validarDisponibilidad()
                || buscarJugador(id) != null
                || !validarNombreDisponible(nombre)) {
            return;
        }

        registrarJugador(id, nombre, avatar, null);
        buscarJugador(id).setPuerto(puerto);
    }

    // Volver a jugar y salir de la partida

    @Override
    public synchronized boolean iniciarSiEstaCompleta() {
        if (estado != EstadoPartida.ESPERA || solicitudAceptada || jugadores.size() != INICIO_AUTOMATICO) {
            return false;
        }
        terminarSolicitud();
        solicitudAceptada = true;
        return true;
    }

    @Override
    public synchronized void reiniciarJuego() {
        idsPartidaAnterior.clear();
        jugadores.forEach(j -> idsPartidaAnterior.add(j.getId()));
        jugadores.clear();
        limpiarJuego();
        estado = EstadoPartida.ESPERA;
        if (idsPartidaAnterior.isEmpty()) {
            reiniciarTodo();
        }
    }

    @Override
    public synchronized boolean regresarJugador(int id, String nombre, String avatar) {
        if (!idsPartidaAnterior.contains(id) || estado != EstadoPartida.ESPERA || solicitudAceptada
                || jugadores.size() >= configuracion.getMaxJugadores() || !validarNombreDisponible(nombre)) {
            return false;
        }
        idsPartidaAnterior.remove(id);
        registrarJugador(id, nombre, avatar, null);
        reasignarAnfitrion();
        return true;
    }

    @Override
    public synchronized boolean quitarJugador(int id) {
        idsPartidaAnterior.remove(id);
        idsSolicitantesPendientes.remove(id);
        boolean estaba = jugadores.removeIf(j -> j.getId() == id);
        if (!jugadores.isEmpty()) {
            reasignarAnfitrion();
        } else if (estado == EstadoPartida.CURSO) {
            // Sin jugadores la partida termina y el Griton la reinicia
            terminar(null);
        } else if (estado != EstadoPartida.FINALIZADA && idsPartidaAnterior.isEmpty()) {
            limpiarJuego();
            reiniciarTodo();
        }
        return estaba;
    }

    @Override
    public synchronized boolean isSolicitudAceptada() {
        return solicitudAceptada;
    }

    // Si el anfitrion ya no esta, lo es el primero que quede
    private void reasignarAnfitrion() {
        if (buscarJugador(idAnfitrion) == null && !jugadores.isEmpty()) {
            idAnfitrion = jugadores.get(0).getId();
        }
    }

    // Tableros, cartas y puntajes nuevos, con los mismos jugadores
    private void limpiarJuego() {
        listaTablero = new ListaTablero();
        mazo = new Mazo();
        historial = new HistorialCartas();
        puntajesReclamados.clear();
        ordenTurnos.clear();
        ganador = null;
        idSolicitante = SIN_SOLICITUD;
        solicitudAceptada = false;
    }

    // Sin nadie en la partida se empieza desde el registro (CU1)
    private void reiniciarTodo() {
        idAnfitrion = SIN_ANFITRION;
        idsSolicitantesPendientes.clear();
        configuracion = Configuracion.porDefecto(configuracion.getDificultad());
        estado = EstadoPartida.ESPERA;
    }

    @Override
    public synchronized int getIdAnfitrion() {

        return idAnfitrion;
    }

    @Override
    public synchronized int getMaxJugadores() {
        return configuracion.getMaxJugadores();
    }

    @Override
    public synchronized List<Jugada> obtenerPuntajes() {
        List<Jugada> puntajes = new ArrayList<>();

        for (TipoJugada tipo : TipoJugada.values()) {
            if (configuracion.estaActivo(tipo)) {
                puntajes.add(new Jugada(
                        tipo, configuracion.puntosDe(tipo)));
            }
        }

        return puntajes;
    }

}
