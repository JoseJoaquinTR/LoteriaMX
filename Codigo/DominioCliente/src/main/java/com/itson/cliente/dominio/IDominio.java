package com.itson.cliente.dominio;

import java.util.Map;

/**
 * Fachada del dominio del cliente. Solo reparte el trabajo a las entidades
 * (Jugador, Tablero, HistorialCartas...): las reglas del juego viven en ellas.
 */
public interface IDominio {

    boolean validarTableroSeleccionado(int[] numerosCartas);

    JugadorInfo asignarTablero(int[] numerosCartas);

    JugadorInfo crearJugadorLocal(int id, String nombre, String avatar);

    void guardarCartaHistorial(int numero, String nombre, String imagen);

    boolean marcarCasilla(int fila, int columna);

    ResultadoJugada reclamarJugada(TipoJugada tipo);

    /**
     * Otro jugador gano este puntaje: el jugador local ya no puede reclamarlo.
     */
    void registrarJugadaDeOtro(TipoJugada tipo);

    // Registrarse como jugador (CU1). Regresan el motivo del error o null.

    String validarDatosRegistro(String nombre, String avatar);

    String validarConfiguracion(int numJugadores, Map<TipoJugada, Integer> puntajes);

    // Volver a jugar: el mismo jugador sin tablero, puntos ni historial.
    void reiniciarPartida();
}
