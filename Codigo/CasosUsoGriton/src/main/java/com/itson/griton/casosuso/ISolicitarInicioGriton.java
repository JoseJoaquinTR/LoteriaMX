package com.itson.griton.casosuso;

// Puerto de entrada de Solicitar inicio (CU3) en el servidor.
public interface ISolicitarInicioGriton {

    void solicitarInicio(int idJugador);

    void responderSolicitud(int idJugador, boolean acepta);

    // TEMPORAL: manda la lista de la sala hasta que exista el CU de unirse a partida
    void jugadoresActualizados();
}
