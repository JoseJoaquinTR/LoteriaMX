package com.itson.cliente.casosuso;

import com.itson.protocolo.dto.ConfiguracionPartidaDTO;

// Puerto de entrada de Registrarse como jugador (CU1) para la red.
public interface IRegistrarJugador {

    // El nombre esta libre y este jugador es el anfitrion.
    void nombreDisponibleRecibido();

    // El nombre esta libre pero ya hay anfitrion.
    void partidaEnConfiguracionRecibida();

    void nombreNoDisponibleRecibido(String mensaje);

    void partidaConfiguradaRecibida(ConfiguracionPartidaDTO configuracion);

    void errorConfiguracionRecibido(String mensaje);
}
