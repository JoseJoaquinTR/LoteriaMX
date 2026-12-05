package com.itson.cliente.casosuso;

import com.itson.cliente.casosuso.dto.CasillaJuegoDTO;
import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.cliente.casosuso.dto.ResultadoJugadaDTO;
import com.itson.cliente.casosuso.dto.TipoJugadaDTO;

/**
 * Puerto de entrada para la vista (el Modelo del MVC): lo que el jugador hace.
 */
public interface ICasoUso {

    JugadorJuegoDTO crearJugador(int id, String nombre, String avatar);

    void unirseAPartida();

    boolean marcarCasilla(CasillaJuegoDTO casilla);

    ResultadoJugadaDTO marcarJugada(TipoJugadaDTO tipo);
}
