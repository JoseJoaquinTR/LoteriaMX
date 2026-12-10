/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.itson.griton.casosuso;

import com.itson.protocolo.dto.RegistroDTO;

/**
 *
 * @author Isaac
 */
public interface IGestionIngreso {

    void solicitarIngreso(int idJugador, RegistroDTO datosJugador, String ipOrigen);

    void responderSolicitud(int idJugador, boolean acepta);

    boolean esAnfitrion(int idJugador);

}
