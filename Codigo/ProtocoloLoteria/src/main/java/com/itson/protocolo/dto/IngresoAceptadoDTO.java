/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.itson.protocolo.dto;

import java.io.Serializable;

/**
 *
 * @author Isaac
 */
public record IngresoAceptadoDTO(
        ConfiguracionPartidaDTO configuracion,
        JugadoresSalaDTO jugadores
        ) implements Serializable {

}
