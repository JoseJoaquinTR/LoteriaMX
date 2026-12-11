package com.itson.cliente.casosuso;

import com.itson.cliente.casosuso.dto.ConfiguracionDTO;

// Puerto de entrada de Registrarse como jugador (CU1) para la vista.
public interface ICasoUsoRegistro {

    void registrarJugador(String nombre, String avatar);

    void configurarPartida(ConfiguracionDTO configuracion);
}
