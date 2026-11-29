package com.itson.cliente.casosuso;

import com.itson.cliente.casosuso.dto.CartaJuegoDTO;
import com.itson.cliente.casosuso.dto.CasillaJuegoDTO;
import com.itson.cliente.casosuso.dto.ResultadoJugadaDTO;
import com.itson.cliente.casosuso.dto.TipoJugadaDTO;

public interface ICasoUso {

    void guardarCartaHistorial(CartaJuegoDTO carta);

    boolean marcarCasilla(CasillaJuegoDTO casilla);

    ResultadoJugadaDTO marcarJugada(TipoJugadaDTO tipo);
}
