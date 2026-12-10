package com.itson.griton.casosuso;

import com.itson.protocolo.dto.Mensaje;

/**
 * Puerto de salida del Griton: avisa a los jugadores. Quien lo implementa (el
 * adaptador de red) es quien sabe a donde escribirle a cada jugador.
 */
public interface IEmisorRedServidor {

    void enviarATodos(Mensaje m);

    void enviarATodosExcepto(Mensaje m, int idJugador);

    void enviarA(Mensaje m, int idJugador);

    // Respuesta directa a quien no esta en la partida (CU1); no lo registra.
    void notificar(Mensaje m, String ip, int puerto);
}
