/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mvcingreso;

import com.itson.cliente.casosuso.ICasoUsoIngreso;
import com.itson.cliente.casosuso.IObservadorIngreso;
import com.itson.cliente.casosuso.IObservadorSalaEspera;
import com.itson.cliente.casosuso.dto.JugadorDTO;
import com.itson.cliente.casosuso.dto.PartidaDTO;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.SwingUtilities;

/**
 *
 * @author Isaac
 */
public class ModeloIngreso implements IObservadorIngreso, IObservadorSalaEspera {

    private String estadoIngreso;
    private int idSolicitante;
    private List<JugadorDTO> listaJugadores = List.of();

    private final List<ISubscriptor> observadores = new CopyOnWriteArrayList<>();

    private final ICasoUsoIngreso casoUso;

    private boolean salaEsperaActiva;
    private JugadorDTO datosSolicitante;
    private PartidaDTO datosPartida;

    public ModeloIngreso(ICasoUsoIngreso casoUso) {
        this.casoUso = casoUso;
    }

    public void registrarObservador(ISubscriptor observador) {
        observadores.add(observador);
    }

    public void solicitarIngreso(JugadorDTO datosJugador) {
        casoUso.solicitarIngreso(datosJugador);
    }

    public void procesarRespuesta(int idJugador, boolean acepta) {
        casoUso.responderSolicitud(idJugador, acepta);
    }

    public void regresarAPartida(JugadorDTO datosJugador) {
        casoUso.regresarAPartida(datosJugador);
    }

    public void salirDePartida() {
        casoUso.salirDePartida();
    }

    public void cambiarVista() {
        salaEsperaActiva = true;
    }

    @Override
    public void notificarPartidaNoDisponible() {
        estadoIngreso = "PARTIDA_NO_DISPONIBLE";
        notificarObservadores();
    }

    @Override
    public void notificarSolicitudEnviada() {
        estadoIngreso = "SOLICITUD_ENVIADA";
        notificarObservadores();
    }

    @Override
    public void notificarSolicitudRechazada() {
        estadoIngreso = "SOLICITUD_RECHAZADA";
        notificarObservadores();
    }

    @Override
    public void notificarIngresoNoPermitido() {
        estadoIngreso = "INGRESO_NO_PERMITIDO";
        notificarObservadores();
    }

    @Override
    public void notificarIngresoAceptado(PartidaDTO datosPartida) {
        this.datosPartida = datosPartida;
        this.listaJugadores = datosPartida.jugadores();
        estadoIngreso = "INGRESO_ACEPTADO";
        notificarObservadores();
    }

    @Override
    public void recibirSolicitudIngreso(JugadorDTO datosSolicitante) {
        this.datosSolicitante = datosSolicitante;
        this.idSolicitante = datosSolicitante.id();
        estadoIngreso = "SOLICITUD_RECIBIDA";
        notificarObservadores();
    }

    @Override
    public void actualizarJugadores(List<JugadorDTO> listaJugadores) {
        this.listaJugadores = List.copyOf(listaJugadores);
        estadoIngreso = "JUGADORES_ACTUALIZADOS";
        notificarObservadores();
    }

    private void notificarObservadores() {
        observadores.forEach(ISubscriptor::update);
    }

    public String getEstadoIngreso() {
        return estadoIngreso;
    }

    public int getIdSolicitante() {
        return idSolicitante;
    }

    public List<JugadorDTO> getListaJugadores() {
        return listaJugadores;
    }

    public JugadorDTO getDatosSolicitante() {
        return datosSolicitante;
    }

    public PartidaDTO getDatosPartida() {
        return datosPartida;
    }

    public boolean isSalaEsperaActiva() {
        return salaEsperaActiva;
    }
}
