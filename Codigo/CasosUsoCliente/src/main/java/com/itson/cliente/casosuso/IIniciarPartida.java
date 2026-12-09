package com.itson.cliente.casosuso;

import com.itson.protocolo.dto.ListaTablerosDTO;
import com.itson.protocolo.dto.TableroDTO;

public interface IIniciarPartida {

    void tablerosDisponiblesRecibidos(ListaTablerosDTO tableros);

    void tableroAsignadoRecibido(TableroDTO tablero);

    void tableroOcupadoRecibido(TableroDTO tablero);

    void esperarJugadoresRecibido();

    void partidaIniciadaRecibida();
}
