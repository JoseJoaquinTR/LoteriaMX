package com.itson.servidor.dominio;

import java.util.List;

/**
 * Puerto del dominio del servidor. Es lo unico que ven los casos de uso: la
 * Partida (raiz del agregado) y sus entidades quedan dentro del componente.
 */
public interface IPartida {

    /**
     * @param numerosCartas las 16 cartas del tablero del jugador, por filas
     */
    void registrarJugador(int id, String nombre, String avatar, int[] numerosCartas);

    // Pasa la partida de ESPERA a CURSO.
    void iniciar();

    /**
     * Saca la siguiente carta del mazo, la guarda en el historial y la regresa.
     * Regresa null cuando la partida ya termino o cuando se acaba el mazo (en
     * ese caso termina la partida y gana quien tenga mas puntos).
     */
    Carta gritarCarta();

    void registrarMarca(int idJugador, int fila, int columna);

    /**
     * Registra un puntaje reclamado. Regresa false si ese puntaje ya lo gano
     * otro jugador o si la partida no esta en curso. Si es la Llena, el jugador
     * gana y la partida termina.
     */
    boolean registrarJugada(int idJugador, TipoJugada tipo);

    boolean estaTerminada();

    /**
     * Los jugadores de la partida con su tablero, en orden de registro.
     */
    List<JugadorInfo> obtenerJugadores();

    /**
     * Quien gano (-1 si la partida no ha terminado) y la tabla de posiciones.
     */
    ResultadoPartida getResultado();

    EstadoPartida getEstado();

    int getNumJugadores();

    // Solicitud de inicio (CU3)
    // En ESPERA, con 2 o 3 jugadores y sin otra solicitud.
    boolean puedeSolicitarInicio();

    // Guarda quien solicito y el solicitante queda aceptado.
    void registrarSolicitud(int idJugador);

    void registrarAceptacion(int idJugador);

    int getNumAceptados();

    boolean todosAceptaron();

    // Borra la solicitud y las aceptaciones.
    void terminarSolicitud();

    List<TableroInfo> obtenerTablerosDisponibles();

    boolean asignarTablero(int idJugador, int numero);

    boolean todosTienenTablero();

    void barajar();

    void definirOrdenTurnos();

    // Registrarse como jugador (CU1)
    // No vacio y sin otro jugador con el mismo nombre (sin importar mayusculas).
    boolean validarNombreDisponible(String nombre);

    boolean existeAnfitrion();

    boolean esAnfitrion(int idJugador);

    // Agrega al anfitrion y deja la partida EN_CONFIGURACION.
    boolean registrarAnfitrion(int id, String nombre, String avatar, int puerto);

    // Regresa el motivo del error o null si quedo configurada.
    String configurarPartida(String dificultad, int maxJugadores, List<Jugada> puntajes);

    // Si el jugador ya esta o todavia cabe en la partida.
    boolean hayCupo(int idJugador);

    // Solicitar unirse a una partida (CU2)
    boolean validarDisponibilidad();

    boolean registrarSolicitudIngreso(int idJugador);

    boolean aceptarSolicitudIngreso(int idJugador);

    void rechazarSolicitudIngreso(int idJugador);

    void agregarJugador(int id, String nombre, String avatar, int puerto);

    int getIdAnfitrion();

    String getDificultad();

    int getMaxJugadores();

    List<Jugada> obtenerPuntajes();

    // Volver a jugar y salir de la partida
    // Con 4 jugadores en ESPERA la marca como aceptada y regresa true.
    boolean iniciarSiEstaCompleta();

    // Al terminar: los jugadores salen y pueden volver sin pedir permiso.
    void reiniciarJuego();

    // Regresa a un jugador de la partida anterior.
    boolean regresarJugador(int id, String nombre, String avatar);

    // Quita al jugador; si era el anfitrion, lo es el siguiente. Regresa si estaba.
    boolean quitarJugador(int id);

    boolean isSolicitudAceptada();
}
