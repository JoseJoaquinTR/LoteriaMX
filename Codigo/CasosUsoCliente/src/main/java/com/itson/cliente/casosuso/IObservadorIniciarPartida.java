package com.itson.cliente.casosuso;

import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.cliente.casosuso.dto.TableroJuegoDTO;
import java.util.List;

public interface IObservadorIniciarPartida {

    void tablerosDisponibles(List<TableroJuegoDTO> tableros);

    void tableroInvalido(TableroJuegoDTO tablero);

    void tableroAsignado(TableroJuegoDTO tablero, JugadorJuegoDTO jugadorLocal);

    void tableroOcupado(TableroJuegoDTO tablero);

    void esperarJugadores();

    void partidaIniciada();
}
