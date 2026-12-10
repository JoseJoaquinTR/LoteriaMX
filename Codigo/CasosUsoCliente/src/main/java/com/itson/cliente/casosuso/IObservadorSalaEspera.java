/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.itson.cliente.casosuso;

import com.itson.cliente.casosuso.dto.JugadorDTO;
import java.util.List;

/**
 *
 * @author Isaac
 */
public interface IObservadorSalaEspera {

    void recibirSolicitudIngreso(JugadorDTO datosSolicitante);

    void actualizarJugadores(List<JugadorDTO> listaJugadores);
}
