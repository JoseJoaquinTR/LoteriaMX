package com.itson.cliente.casosuso;

import com.itson.cliente.casosuso.dto.TableroJuegoDTO;

public interface ICasoUsoIniciarPartida {

    void solicitarTablerosDisponibles();

    void elegirTablero(TableroJuegoDTO tablero);
}
