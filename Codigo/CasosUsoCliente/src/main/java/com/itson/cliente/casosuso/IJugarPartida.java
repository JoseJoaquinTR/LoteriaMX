package com.itson.cliente.casosuso;

import com.itson.protocolo.dto.CartaDTO;
import com.itson.protocolo.dto.CasillaDTO;
import com.itson.protocolo.dto.FinPartidaDTO;
import com.itson.protocolo.dto.InicioJuegoDTO;
import com.itson.protocolo.dto.JugadaDTO;

/**
 * Puerto de entrada para la red: lo que avisa el servidor durante el juego.
 */
public interface IJugarPartida {

    /**
     * El juego empieza: llegan los jugadores de la partida con su tablero.
     */
    void juegoIniciado(InicioJuegoDTO inicio);

    void cartaRecibida(CartaDTO carta);

    void casillaMarcadaRecibida(int idJugador, CasillaDTO casilla);

    void jugadaReclamadaRecibida(int idJugador, JugadaDTO jugada);

    /**
     * El servidor no acepto un puntaje que reclamo este jugador porque otro lo
     * gano antes.
     */
    void jugadaRechazadaRecibida(JugadaDTO jugada);

    void partidaTerminada(FinPartidaDTO fin);
}
