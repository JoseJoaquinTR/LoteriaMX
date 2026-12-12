package com.itson.griton.casosuso;

// Puerto de entrada de Solicitar inicio (CU3) en el servidor.
public interface ISolicitarInicioGriton {

    void solicitarInicio(int idJugador);

    void responderSolicitud(int idJugador, boolean acepta);

    // Si entra o sale un jugador con una solicitud activa, se cancela.
    void jugadoresActualizados(int idJugador);
}
