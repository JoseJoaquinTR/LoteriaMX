/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mvcingreso;

import com.itson.cliente.casosuso.dto.JugadorDTO;

/**
 *
 * @author Isaac
 */
public class ControladorIngreso {

    private final ModeloIngreso modelo;

    public ControladorIngreso(ModeloIngreso modelo) {
        this.modelo = modelo;
    }

    public void solicitarIngreso(JugadorDTO datosJugador) {
        modelo.solicitarIngreso(datosJugador);
    }

    public void procesarRespuesta(int idJugador, boolean acepta) {
        modelo.procesarRespuesta(idJugador, acepta);
    }

    public void cambiarASalaEspera() {
        modelo.cambiarVista();
    }

    public void regresarAPartida(JugadorDTO datosJugador) {
        modelo.regresarAPartida(datosJugador);
    }

    public void salirDePartida() {
        modelo.salirDePartida();
    }
}