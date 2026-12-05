package com.itson.cliente.casosuso;

import com.itson.cliente.casosuso.dto.CartaJuegoDTO;
import com.itson.cliente.casosuso.dto.CasillaJuegoDTO;
import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.cliente.casosuso.dto.ResultadoPartidaDTO;
import com.itson.cliente.casosuso.dto.TipoJugadaDTO;
import java.util.List;

/**
 * Puerto de salida hacia la vista: lo que el caso de uso le avisa.
 */
public interface IObservadorPartida {

    /**
     * Los otros jugadores de la partida (sin el jugador local).
     */
    void jugadoresPartida(List<JugadorJuegoDTO> remotos);

    void cartaGritada(CartaJuegoDTO carta);

    void casillaMarcada(int idJugador, CasillaJuegoDTO casilla);

    void jugadaMarcada(int idJugador, TipoJugadaDTO tipo);

    /**
     * Un puntaje que reclamo el jugador local no se le dio porque otro lo gano
     * antes.
     */
    void jugadaRechazada(TipoJugadaDTO tipo);

    void partidaTerminada(ResultadoPartidaDTO resultado);
}
