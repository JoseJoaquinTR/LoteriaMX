package com.itson.cliente.casosuso;

// Puerto de salida de Solicitar inicio hacia la vista.
public interface IObservadorSolicitud {

    void updateSolicitudRecibida(int idSolicitante, int total);

    void updateAceptacion(int idJugador, int aceptados, int total);

    void updateRechazo(int idJugador);

    void updateSolicitudAceptada();

    void updateSolicitudRechazada();
}
