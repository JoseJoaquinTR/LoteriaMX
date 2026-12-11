/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mvcingreso;

import mvcregistro.ModeloRegistro;
import javax.swing.SwingUtilities;

/**
 *
 * @author Isaac
 */
public class FrmRegistro implements ISubscriptor {

    private final ControladorIngreso controlador;
    private final ModeloIngreso modelo;
    private final ModeloRegistro modeloRegistro;

    public FrmRegistro(ControladorIngreso controlador, ModeloIngreso modelo, ModeloRegistro modeloRegistro) {

        this.controlador = controlador;
        this.modelo = modelo;
        this.modeloRegistro = modeloRegistro;
    }

    @Override
    public void update() {

        String estado = modelo.getEstadoIngreso();

        switch (estado) {
            case "PARTIDA_NO_DISPONIBLE" ->
                mostrarPartidaNoDisponible();

            case "SOLICITUD_ENVIADA" ->
                mostrarSolicitudEnviada();

            case "SOLICITUD_RECHAZADA" ->
                mostrarSolicitudRechazada();

            case "INGRESO_NO_PERMITIDO" ->
                mostrarIngresoNoDisponible();

            case "INGRESO_ACEPTADO" -> {
                var datosPartida = modelo.getDatosPartida();

                SwingUtilities.invokeLater(() -> {
                    controlador.cambiarASalaEspera();
                    modeloRegistro.updatePartidaConfigurada(datosPartida);
                });
            }
        }
    }

    public void mostrarPartidaNoDisponible() {
        modeloRegistro.mostrarResultadoIngreso(
                "La partida no está disponible");
    }

    public void mostrarSolicitudEnviada() {
        modeloRegistro.mostrarResultadoIngreso(
                "Solicitud enviada. Esperando respuesta del anfitrión");
    }

    public void mostrarSolicitudRechazada() {
        modeloRegistro.mostrarResultadoIngreso(
                "El anfitrión rechazó tu solicitud");
    }

    public void mostrarIngresoNoDisponible() {
        modeloRegistro.mostrarResultadoIngreso(
                "Ya no es posible ingresar a la partida");
    }
}
