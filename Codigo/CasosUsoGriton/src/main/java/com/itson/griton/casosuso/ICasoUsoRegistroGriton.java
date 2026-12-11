package com.itson.griton.casosuso;

import com.itson.protocolo.dto.ConfiguracionPartidaDTO;
import com.itson.protocolo.dto.RegistroDTO;

// Puerto de entrada de Registrarse como jugador (CU1) en el servidor.
public interface ICasoUsoRegistroGriton {

    void setEmisor(IEmisorRedServidor emisor);

    // Regresa true solo si este jugador quedo en la partida como anfitrion.
    boolean validarNombre(int idJugador, String ip, RegistroDTO registro);

    // Regresa true si la partida quedo configurada.
    boolean configurarPartida(int idJugador, ConfiguracionPartidaDTO configuracion);

    boolean hayCupo(int idJugador);
}
