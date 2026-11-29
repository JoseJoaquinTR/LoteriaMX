package com.itson.cliente.casosuso;

import com.itson.protocolo.dto.CartaDTO;
import com.itson.protocolo.dto.CasillaDTO;
import com.itson.protocolo.dto.JugadaDTO;

public interface IJugarPartida {

    void cartaRecibida(CartaDTO carta);

    void finDeMazoRecibido();

    void casillaMarcadaRecibida(int idJugador, CasillaDTO casilla);

    void jugadaReclamadaRecibida(int idJugador, JugadaDTO jugada);
}
