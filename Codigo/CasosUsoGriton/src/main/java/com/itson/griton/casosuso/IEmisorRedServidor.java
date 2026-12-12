package com.itson.griton.casosuso;

import com.itson.protocolo.dto.Mensaje;

/**
 * Puerto de salida del Griton: avisa a los jugadores. Quien lo implementa (el
 * adaptador de red) es quien sabe a donde escribirle a cada jugador.
 */
public interface IEmisorRedServidor extends INotificadorCartas {

    void enviarATodos(Mensaje m);

    void enviarATodosExcepto(Mensaje m, int idJugador);

    void enviarA(Mensaje m, int idJugador);

    @Override
    void notificar(Mensaje m, String ip, int puerto);
    
    void registrarIp(int idJugador, String ip);

    // Deja de avisarle a ese jugador.
    void quitarIp(int idJugador);
}