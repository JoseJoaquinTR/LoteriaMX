package com.itson.cliente.casosuso;

import com.itson.cliente.casosuso.dto.CartaJuegoDTO;
import com.itson.cliente.casosuso.dto.CasillaJuegoDTO;
import com.itson.cliente.casosuso.dto.TipoJugadaDTO;

public interface IObservadorPartida {

    void cartaGritada(CartaJuegoDTO carta);

    void noCarta();

    void casillaMarcada(int idJugador, CasillaJuegoDTO casilla);

    void jugadaMarcada(int idJugador, TipoJugadaDTO tipo);
}
