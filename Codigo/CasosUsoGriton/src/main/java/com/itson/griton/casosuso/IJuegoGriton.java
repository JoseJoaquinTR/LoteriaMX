package com.itson.griton.casosuso;

import com.itson.protocolo.dto.CasillaDTO;
import com.itson.protocolo.dto.JugadaDTO;
import com.itson.protocolo.dto.RegistroDTO;

public interface IJuegoGriton {

    void jugadorRegistrado(int idJugador, String ip, RegistroDTO registro);

    void casillaMarcadaRecibida(int idJugador, CasillaDTO casilla);

    void jugadaReclamadaRecibida(int idJugador, JugadaDTO jugada);

    void gritarCarta();

    boolean hayCartas();

    boolean hayJugadores();
}
