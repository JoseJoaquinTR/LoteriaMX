package com.itson.griton.casosuso;

import com.itson.protocolo.dto.CasillaDTO;
import com.itson.protocolo.dto.JugadaDTO;
import com.itson.protocolo.dto.RegistroDTO;

/**
 * Puerto de entrada del caso de uso Jugar partida del lado del servidor.
 * Lo usa el adaptador de red cuando llega algo de un jugador.
 */
public interface IJuegoGriton {

    void jugadorRegistrado(int idJugador, RegistroDTO registro);

    void casillaMarcadaRecibida(int idJugador, CasillaDTO casilla);

    void jugadaReclamadaRecibida(int idJugador, JugadaDTO jugada);

    /**
     * Grita la siguiente carta a los jugadores. Regresa false cuando ya no
     * quedan cartas (en ese caso avisa FIN_MAZO).
     */
    boolean gritarCarta();

    boolean hayJugadores();
}
