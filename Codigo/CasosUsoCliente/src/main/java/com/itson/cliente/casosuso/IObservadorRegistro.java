package com.itson.cliente.casosuso;

import com.itson.cliente.casosuso.dto.JugadorDTO;
import com.itson.cliente.casosuso.dto.PartidaDTO;

// Puerto de salida de Registrarse como jugador (CU1) hacia la vista.
public interface IObservadorRegistro {

    void updateAnfitrionAsignado(JugadorDTO jugador);

    // Invitado con nombre valido: puede solicitar unirse (CU2).
    void updateJugadorRegistrado(JugadorDTO jugador);

    void updatePartidaConfigurada(PartidaDTO partida);

    void updateErrorRegistro(String mensaje);

    void updateErrorConfiguracion(String mensaje);
}
