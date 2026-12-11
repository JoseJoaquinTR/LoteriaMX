/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.itson.cliente.casosuso;

import com.itson.protocolo.dto.IngresoAceptadoDTO;
import com.itson.protocolo.dto.JugadoresSalaDTO;
import com.itson.protocolo.dto.RegistroDTO;

/**
 *
 * @author Isaac
 */
public interface IRecepcionIngreso {

    void partidaNoDisponible();

    void solicitudEnviada();

    void recibirSolicitudIngreso(int idJugador, RegistroDTO datosSolicitante);

    void solicitudRechazada();

    void ingresoNoPermitido();

    void ingresoAceptado(IngresoAceptadoDTO datosPartida);

    void jugadoresActualizados(JugadoresSalaDTO listaJugadores);
}
