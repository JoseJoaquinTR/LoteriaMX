package com.itson.griton.casosuso;

import com.itson.protocolo.dto.CasillaDTO;
import com.itson.protocolo.dto.JugadaDTO;
import com.itson.protocolo.dto.RegistroDTO;

/**
 * Puerto de entrada del caso de uso Jugar partida del lado del servidor.
 * Lo usa el adaptador de red cuando llega algo de un jugador, y quien maneja el
 * ritmo del juego (hoy AppServidor) para iniciar y pedir cada carta.
 */
public interface IJuegoGriton {

    void jugadorRegistrado(int idJugador, RegistroDTO registro);

    /**
     * Arranca el juego: avisa a todos los jugadores con quienes van a jugar y
     * el tablero de cada uno. Es el punto donde se conecta Iniciar partida.
     */
    void iniciarJuego();

    void casillaMarcadaRecibida(int idJugador, CasillaDTO casilla);

    void jugadaReclamadaRecibida(int idJugador, JugadaDTO jugada);

    /**
     * Grita la siguiente carta a los jugadores. Regresa false cuando la partida
     * ya termino (por Llena o porque se acabo el mazo); en ese caso ya se aviso
     * el resultado a todos.
     */
    boolean gritarCarta();

    boolean hayJugadores();
}
