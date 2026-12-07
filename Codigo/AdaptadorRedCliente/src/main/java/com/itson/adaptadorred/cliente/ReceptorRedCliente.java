package com.itson.adaptadorred.cliente;

import com.itson.cliente.casosuso.IJugarPartida;
import com.itson.cliente.casosuso.ISolicitarInicio;
import com.itson.componentecomunicacion.IReceptorExterno;
import com.itson.protocolo.dto.CartaDTO;
import com.itson.protocolo.dto.CasillaDTO;
import com.itson.protocolo.dto.FinPartidaDTO;
import com.itson.protocolo.dto.InicioJuegoDTO;
import com.itson.protocolo.dto.JugadaDTO;
import com.itson.protocolo.dto.Mensaje;
import com.itson.protocolo.dto.SolicitudDTO;
import com.itson.protocolo.traduccion.TraductorMensajes;

public class ReceptorRedCliente implements IReceptorExterno {

    private final TraductorMensajes traductor = new TraductorMensajes();
    private IJugarPartida casoUso;
    private ISolicitarInicio solicitarInicio;

    public void setCasoUso(IJugarPartida casoUso) {
        this.casoUso = casoUso;
    }

    public void setSolicitarInicio(ISolicitarInicio solicitarInicio) {
        this.solicitarInicio = solicitarInicio;
    }

    @Override
    public void recibir(byte[] datos, String ipOrigen) {
        Mensaje m = traductor.traducirAMensaje(datos);
        switch (m.getTipo()) {
            case INICIO_JUEGO ->
                casoUso.juegoIniciado((InicioJuegoDTO) m.getContenido());
            case CARTA_CANTADA ->
                casoUso.cartaRecibida((CartaDTO) m.getContenido());
            case MARCAR_CASILLA ->
                casoUso.casillaMarcadaRecibida(m.getIdJugador(), (CasillaDTO) m.getContenido());
            case RECLAMAR_JUGADA ->
                casoUso.jugadaReclamadaRecibida(m.getIdJugador(), (JugadaDTO) m.getContenido());
            case JUGADA_RECHAZADA ->
                casoUso.jugadaRechazadaRecibida((JugadaDTO) m.getContenido());
            case FIN_PARTIDA ->
                casoUso.partidaTerminada((FinPartidaDTO) m.getContenido());
            case SOLICITUD_INICIO ->
                solicitarInicio.solicitudRecibida(m.getIdJugador(), ((SolicitudDTO) m.getContenido()).getTotal());
            case ACEPTACION -> {
                SolicitudDTO avance = (SolicitudDTO) m.getContenido();
                solicitarInicio.aceptacionRecibida(m.getIdJugador(), avance.getAceptados(), avance.getTotal());
            }
            case RECHAZO ->
                solicitarInicio.rechazoRecibido(m.getIdJugador());
            case SOLICITUD_ACEPTADA ->
                solicitarInicio.solicitudAceptada();
            case SOLICITUD_RECHAZADA ->
                solicitarInicio.solicitudRechazada();
            default -> {
            }
        }
    }
}
