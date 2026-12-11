/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.itson.cliente.casosuso;

import com.itson.cliente.casosuso.dto.PartidaDTO;

/**
 *
 * @author Isaac
 */
public interface IObservadorIngreso {

    void notificarPartidaNoDisponible();

    void notificarSolicitudEnviada();

    void notificarSolicitudRechazada();

    void notificarIngresoNoPermitido();

    void notificarIngresoAceptado(PartidaDTO datosPartida);
}
