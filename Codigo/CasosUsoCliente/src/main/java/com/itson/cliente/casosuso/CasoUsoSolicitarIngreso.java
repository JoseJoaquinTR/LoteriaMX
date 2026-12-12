/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.itson.cliente.casosuso;

import com.itson.cliente.casosuso.dto.JugadorDTO;
import com.itson.cliente.casosuso.dto.PartidaDTO;
import com.itson.cliente.dominio.IDominio;
import com.itson.protocolo.dto.*;
import com.itson.protocolo.mensajes.TipoMensaje;
import java.util.ArrayList;
import java.util.List;

public class CasoUsoSolicitarIngreso implements ICasoUsoIngreso, IRecepcionIngreso {

    private final IEmisorRed emisorRed;
    private IObservadorIngreso observadorIngreso;
    private IObservadorSalaEspera observadorSalaEspera;
    private final IDominio dominio;

    private final int idJugador;
    private final int puertoLocal;

    public CasoUsoSolicitarIngreso(IDominio dominio, IEmisorRed emisorRed, int idJugador, int puertoLocal) {

        this.dominio = dominio;
        this.emisorRed = emisorRed;
        this.idJugador = idJugador;
        this.puertoLocal = puertoLocal;
    }

    public void setObservadorIngreso(IObservadorIngreso observadorIngreso) {
        this.observadorIngreso = observadorIngreso;
    }

    public void setObservadorSalaEspera(IObservadorSalaEspera observadorSalaEspera) {
        this.observadorSalaEspera = observadorSalaEspera;
    }

    @Override
    public void solicitarIngreso(JugadorDTO datosJugador) {
        emisorRed.enviar(prepararSolicitud(datosJugador));
    }

    @Override
    public void regresarAPartida(JugadorDTO datosJugador) {
        dominio.reiniciarPartida();
        RegistroDTO registro = new RegistroDTO(datosJugador.nombre(), datosJugador.avatar(), new CartaDTO[0], puertoLocal);
        emisorRed.enviar(new Mensaje(TipoMensaje.REGRESAR_A_PARTIDA, idJugador, registro));
    }

    @Override
    public void salirDePartida() {
        emisorRed.enviar(new Mensaje(TipoMensaje.SALIR_DE_PARTIDA, idJugador, null));
    }

    private Mensaje prepararSolicitud(JugadorDTO datosJugador) {

        RegistroDTO registro = new RegistroDTO(datosJugador.nombre(), datosJugador.avatar(), new CartaDTO[0], puertoLocal);

        return new Mensaje(TipoMensaje.SOLICITUD_INGRESO, idJugador, registro);
    }

    @Override
    public void partidaNoDisponible() {
        observadorIngreso.notificarPartidaNoDisponible();
    }

    @Override
    public void solicitudEnviada() {
        observadorIngreso.notificarSolicitudEnviada();
    }

    @Override
    public void recibirSolicitudIngreso(int idJugador,
            RegistroDTO datosSolicitante) {

        JugadorDTO solicitante = new JugadorDTO(idJugador, datosSolicitante.nombre(), datosSolicitante.avatar(), false);

        observadorSalaEspera.recibirSolicitudIngreso(solicitante);
    }

    @Override
    public void responderSolicitud(int idJugador, boolean acepta) {

        emisorRed.enviar(prepararRespuesta(idJugador, acepta));
    }

    private Mensaje prepararRespuesta(int idJugador, boolean acepta) {

        RespuestaIngresoDTO respuesta = new RespuestaIngresoDTO(idJugador, acepta);

        return new Mensaje(TipoMensaje.RESPUESTA_SOLICITUD, this.idJugador, respuesta);
    }

    @Override
    public void solicitudRechazada() {
        observadorIngreso.notificarSolicitudRechazada();
    }

    @Override
    public void ingresoNoPermitido() {
        observadorIngreso.notificarIngresoNoPermitido();
    }

    @Override
    public void ingresoAceptado(IngresoAceptadoDTO datosPartida) {

        List<JugadorDTO> jugadores = convertirJugadores(datosPartida.jugadores());

        JugadorDTO jugadorLocal = jugadores.stream()
                .filter(j -> j.id() == idJugador)
                .findFirst()
                .orElseThrow();

        dominio.crearJugadorLocal(
                jugadorLocal.id(),
                jugadorLocal.nombre(),
                jugadorLocal.avatar());

        PartidaDTO partida = new PartidaDTO(
                "ESPERA",
                jugadores.get(0),
                jugadores,
                MapeadorDTO.aDTO(datosPartida.configuracion()));

        observadorIngreso.notificarIngresoAceptado(partida);
    }

    @Override
    public void jugadoresActualizados(JugadoresSalaDTO listaJugadores) {

        observadorSalaEspera.actualizarJugadores(convertirJugadores(listaJugadores));
    }

    private List<JugadorDTO> convertirJugadores(JugadoresSalaDTO listaJugadores) {

        List<JugadorDTO> jugadores = new ArrayList<>();

        JugadorPartidaDTO[] datos = listaJugadores.jugadores();

        for (int i = 0; i < datos.length; i++) {
            JugadorPartidaDTO jugador = datos[i];

            jugadores.add(new JugadorDTO(
                    jugador.id(),
                    jugador.nombre(),
                    jugador.avatar(),
                    i == 0));
        }

        return jugadores;
    }
}
