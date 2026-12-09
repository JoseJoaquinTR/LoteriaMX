package com.itson.cliente.casosuso;

import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import java.util.List;

// Puerto de salida de Solicitar inicio hacia la vista.
public interface IObservadorSolicitud {

    void updateSolicitudRecibida(int idSolicitante, int total);

    void updateAceptacion(int idJugador, int aceptados, int total);

    void updateRechazo(int idJugador);

    void updateSolicitudAceptada();

    void updateSolicitudRechazada();

    void updateJugadores(List<JugadorJuegoDTO> jugadores);
}
