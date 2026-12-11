/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mvcingreso;

import com.itson.cliente.casosuso.dto.JugadorDTO;
import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import mvcsalaespera.ModeloSalaEspera;

/**
 *
 * @author Isaac
 */
public class FrmSalaEspera implements ISubscriptor {

    private final ControladorIngreso controlador;
    private final ModeloIngreso modelo;
    private ModeloSalaEspera modeloSala;

    public FrmSalaEspera(ControladorIngreso controlador,          ModeloIngreso modelo) {

        this.controlador = controlador;
        this.modelo = modelo;
    }

    public void setModeloSala(ModeloSalaEspera modeloSala) {
        this.modeloSala = modeloSala;
    }

    @Override
    public void update() {

        switch (modelo.getEstadoIngreso()) {
            case "SOLICITUD_RECIBIDA" ->
                mostrarSolicitudIngreso();

            case "JUGADORES_ACTUALIZADOS" ->
                actualizarJugadores();
        }
    }

    public void mostrarSolicitudIngreso() {

        JugadorDTO solicitante = modelo.getDatosSolicitante();

        SwingUtilities.invokeLater(() -> {

            int respuesta = JOptionPane.showConfirmDialog(
                    null,
                    solicitante.nombre()
                    + " solicita unirse a la partida.",
                    "Solicitud de ingreso",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);

            responderSolicitud(
                    solicitante.id(),
                    respuesta == JOptionPane.YES_OPTION);
        });
    }

    public void responderSolicitud(int idJugador, boolean acepta) {
        controlador.procesarRespuesta(idJugador, acepta);
    }

    public void actualizarJugadores() {

        List<JugadorJuegoDTO> jugadores = modelo.getListaJugadores()
                .stream()
                .map(j -> new JugadorJuegoDTO(
                j.id(),
                j.nombre(),
                j.avatar(),
                List.of()))
                .toList();

        SwingUtilities.invokeLater(() -> {
            if (modeloSala != null) {
                modeloSala.setJugadores(jugadores);
            }
        });
    }
}
