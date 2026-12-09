package com.itson.cliente.casosuso;

import com.itson.protocolo.dto.JugadoresSalaDTO;

// Puerto de entrada de Solicitar inicio (CU3): lo usan la vista y la red.
public interface ISolicitarInicio {

    void solicitarInicio();

    void responderSolicitud(boolean acepta);

    void solicitudRecibida(int idSolicitante, int total);

    void aceptacionRecibida(int idJugador, int aceptados, int total);

    void rechazoRecibido(int idJugador);

    void solicitudAceptada();

    // El servidor no permitio la solicitud.
    void solicitudRechazada();

    // Jugadores que estan en la sala.
    void jugadoresSalaRecibidos(JugadoresSalaDTO sala);
}
