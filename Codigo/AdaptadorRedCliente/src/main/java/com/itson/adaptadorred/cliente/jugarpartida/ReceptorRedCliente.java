package com.itson.adaptadorred.cliente.jugarpartida;

import com.itson.cliente.casosuso.IJugarPartida;
import com.itson.cliente.casosuso.conversion.TraductorMensajes;
import com.itson.componentecomunicacion.IReceptorExterno;
import com.itson.protocolo.dto.CartaDTO;
import com.itson.protocolo.dto.CasillaDTO;
import com.itson.protocolo.dto.JugadaDTO;
import com.itson.protocolo.dto.Mensaje;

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
            case CARTA_CANTADA ->
                casoUso.cartaRecibida((CartaDTO) m.getContenido());
            case FIN_MAZO ->
                casoUso.finDeMazoRecibido();
            case MARCAR_CASILLA ->
                casoUso.casillaMarcadaRecibida(m.getIdJugador(), (CasillaDTO) m.getContenido());
            case RECLAMAR_JUGADA ->
                casoUso.jugadaReclamadaRecibida(m.getIdJugador(), (JugadaDTO) m.getContenido());
            default -> {
            }
        }
    }
}
