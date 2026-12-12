/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.itson.cliente.casosuso;

import com.itson.cliente.casosuso.dto.JugadorDTO;

/**
 *
 * @author Isaac
 */
public interface ICasoUsoIngreso {

    void solicitarIngreso(JugadorDTO datosJugador);

    void responderSolicitud(int idJugador, boolean acepta);

    // Volver a jugar: regresa a la sala con los mismos datos.
    void regresarAPartida(JugadorDTO datosJugador);

    // Avisa al servidor que el jugador se fue.
    void salirDePartida();
}
