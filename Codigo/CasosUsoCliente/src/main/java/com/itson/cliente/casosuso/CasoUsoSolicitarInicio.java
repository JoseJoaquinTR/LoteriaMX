package com.itson.cliente.casosuso;

import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.protocolo.dto.JugadorPartidaDTO;
import com.itson.protocolo.dto.JugadoresSalaDTO;
import com.itson.protocolo.dto.Mensaje;
import com.itson.protocolo.dto.SolicitudDTO;
import com.itson.protocolo.mensajes.TipoMensaje;
import java.util.ArrayList;
import java.util.List;

// Caso de uso Solicitar inicio (CU3) del cliente. Envia y avisa, las reglas las decide el servidor.
class CasoUsoSolicitarInicio implements ICasoUsoSolicitarInicio {

    private final int jugadorLocal;
    private IEmisorRed emisor;
    private IObservadorSolicitud observador;
    private boolean inicioPendiente;

    CasoUsoSolicitarInicio(int jugadorLocal) {
        this.jugadorLocal = jugadorLocal;
    }

    @Override
    public void setEmisor(IEmisorRed emisor) {
        this.emisor = emisor;
    }

    @Override
    public synchronized void setObservador(IObservadorSolicitud observador) {
        this.observador = observador;

        if (inicioPendiente && observador != null) {
            inicioPendiente = false;
            observador.updateSolicitudAceptada();
        }
    }

    @Override
    public void solicitarInicio() {
        emisor.enviar(new Mensaje(TipoMensaje.SOLICITAR_INICIO, jugadorLocal, null));
    }

    @Override
    public void responderSolicitud(boolean acepta) {
        emisor.enviar(new Mensaje(TipoMensaje.RESPONDER_SOLICITUD, jugadorLocal, new SolicitudDTO(0, 0, acepta)));
    }

    @Override
    public void solicitudRecibida(int idSolicitante, int total) {
        observador.updateSolicitudRecibida(idSolicitante, total);
    }

    @Override
    public void aceptacionRecibida(int idJugador, int aceptados, int total) {
        observador.updateAceptacion(idJugador, aceptados, total);
    }

    @Override
    public void rechazoRecibido(int idJugador) {
        observador.updateRechazo(idJugador);
    }

    @Override
    public synchronized void solicitudAceptada() {
        if (observador == null) {
            inicioPendiente = true;
            return;
        }

        observador.updateSolicitudAceptada();
    }

    @Override
    public void solicitudRechazada() {
        observador.updateSolicitudRechazada();
    }

    @Override
    public void jugadoresSalaRecibidos(JugadoresSalaDTO sala) {
        List<JugadorJuegoDTO> jugadores = new ArrayList<>();
        for (JugadorPartidaDTO jugador : sala.jugadores()) {
            jugadores.add(new JugadorJuegoDTO(jugador.id(), jugador.nombre(), jugador.avatar(), List.of()));
        }
        observador.updateJugadores(jugadores);
    }
}
