package com.itson.griton.casosuso;

import com.itson.protocolo.dto.TableroDTO;

public interface IIniciarPartidaGriton {

    void tablerosDisponiblesSolicitados(int idJugador);

    void tableroElegido(int idJugador, TableroDTO tablero);
}
