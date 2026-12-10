package com.itson.griton.casosuso;

import com.itson.protocolo.dto.JugadoresSalaDTO;
import com.itson.protocolo.dto.Mensaje;
import com.itson.protocolo.dto.SolicitudDTO;
import com.itson.protocolo.mensajes.TipoMensaje;
import com.itson.servidor.dominio.IPartida;

// Caso de uso Solicitar inicio (CU3) del Griton. Las reglas las decide la Partida.
class CasoUsoSolicitarInicio implements ICasoUsoSolicitarInicioGriton {

    private static final int ID_GRITON = -1;

    private final IPartida partida;
    private IEmisorRedServidor emisor;
    private IObservadorInicio observador;

    CasoUsoSolicitarInicio(IPartida partida) {
        this.partida = partida;
    }

    @Override
    public void setEmisor(IEmisorRedServidor emisor) {
        this.emisor = emisor;
    }

    @Override
    public void setObservador(IObservadorInicio observador) {
        this.observador = observador;
    }

    @Override
    public synchronized void solicitarInicio(int idJugador) {
        if (!partida.puedeSolicitarInicio()) {
            emisor.enviarA(new Mensaje(TipoMensaje.SOLICITUD_RECHAZADA, ID_GRITON, null), idJugador);
            return;
        }
        partida.registrarSolicitud(idJugador);
        SolicitudDTO aviso = new SolicitudDTO(partida.getNumAceptados(), partida.getNumJugadores(), true);
        emisor.enviarATodosExcepto(new Mensaje(TipoMensaje.SOLICITUD_INICIO, idJugador, aviso), idJugador);
    }

    @Override
    public synchronized void responderSolicitud(int idJugador, boolean acepta) {
        // Sin solicitud activa no hay aceptados
        if (partida.getNumAceptados() == 0) {
            return;
        }
        if (!acepta) {
            partida.terminarSolicitud();
            emisor.enviarATodos(new Mensaje(TipoMensaje.RECHAZO, idJugador, null));
            return;
        }
        // Si no cambia, ya habia aceptado o no es de la partida
        int antes = partida.getNumAceptados();
        partida.registrarAceptacion(idJugador);
        if (partida.getNumAceptados() == antes) {
            return;
        }
        SolicitudDTO avance = new SolicitudDTO(partida.getNumAceptados(), partida.getNumJugadores(), true);
        emisor.enviarATodos(new Mensaje(TipoMensaje.ACEPTACION, idJugador, avance));
        if (partida.todosAceptaron()) {
            partida.terminarSolicitud();
            emisor.enviarATodos(new Mensaje(TipoMensaje.SOLICITUD_ACEPTADA, ID_GRITON, null));
            if (observador != null) {
                observador.solicitudAceptada();
            }
        }
    }

    @Override
    public synchronized void jugadoresActualizados(int idJugadorNuevo) {
        if (partida.getNumAceptados() > 0) {
            partida.terminarSolicitud();
            emisor.enviarATodosExcepto(new Mensaje(TipoMensaje.SOLICITUD_RECHAZADA, ID_GRITON, null), idJugadorNuevo);
        }
        JugadoresSalaDTO sala = new JugadoresSalaDTO(MapeadorDTO.aDTO(partida.obtenerJugadores()).jugadores());
        emisor.enviarATodos(new Mensaje(TipoMensaje.JUGADORES_SALA, ID_GRITON, sala));
    }
}
