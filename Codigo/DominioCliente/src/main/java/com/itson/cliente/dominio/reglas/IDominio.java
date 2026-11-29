package com.itson.cliente.dominio.reglas;

import com.itson.cliente.dominio.entidades.Carta;
import com.itson.cliente.dominio.entidades.Casilla;
import com.itson.cliente.dominio.entidades.Jugador;
import com.itson.cliente.dominio.enums.ResultadoJugada;
import com.itson.cliente.dominio.enums.TipoJugada;

public interface IDominio {

    void setJugadorLocal(Jugador jugador);

    void guardarCartaHistorial(Carta carta);

    boolean validarMarca(Casilla casilla);

    ResultadoJugada validarMarca(TipoJugada tipo);

    void aplicarMarca(Casilla casilla);

    void aplicarMarca(TipoJugada tipo);
}
