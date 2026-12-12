package com.itson.griton.casosuso;

import com.itson.protocolo.dto.TableroDTO;

public interface IIniciarPartidaGriton {

    void tablerosDisponiblesSolicitados(int idJugador);

    void tableroElegido(int idJugador, TableroDTO tablero);

    // Si alguien sale mientras eligen, los que quedan pueden ya tener tablero.
    void jugadorSalio();
}
