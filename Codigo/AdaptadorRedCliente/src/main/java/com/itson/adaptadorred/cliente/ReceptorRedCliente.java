package com.itson.adaptadorred.cliente;

import com.itson.cliente.casosuso.IJugarPartida;
import com.itson.componentecomunicacion.IReceptorExterno;
import com.itson.protocolo.dto.CartaDTO;
import com.itson.protocolo.dto.CasillaDTO;
import com.itson.protocolo.dto.FinPartidaDTO;
import com.itson.protocolo.dto.InicioJuegoDTO;
import com.itson.protocolo.dto.JugadaDTO;
import com.itson.protocolo.dto.Mensaje;
import com.itson.protocolo.traduccion.TraductorMensajes;

public class ReceptorRedCliente implements IReceptorExterno {

    private final TraductorMensajes traductor = new TraductorMensajes();
    private IJugarPartida casoUso;

    public void setCasoUso(IJugarPartida casoUso) {
        this.casoUso = casoUso;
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
            default -> {
            }
        }
    }
}
