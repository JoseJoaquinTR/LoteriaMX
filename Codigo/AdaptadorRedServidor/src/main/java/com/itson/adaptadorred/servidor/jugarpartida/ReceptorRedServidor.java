package com.itson.adaptadorred.servidor.jugarpartida;

import com.itson.componentecomunicacion.IReceptorExterno;
import com.itson.griton.casosuso.IJuegoGriton;
import com.itson.griton.casosuso.conversion.TraductorMensajes;
import com.itson.protocolo.dto.CasillaDTO;
import com.itson.protocolo.dto.JugadaDTO;
import com.itson.protocolo.dto.Mensaje;
import com.itson.protocolo.dto.RegistroDTO;

public class ReceptorRedServidor implements IReceptorExterno {

    private final TraductorMensajes traductor = new TraductorMensajes();
    private IJuegoGriton juego;

    public void setJuego(IJuegoGriton juego) {
        this.juego = juego;
    }

    @Override
    public void recibir(byte[] datos, String ipOrigen) {
        Mensaje m = traductor.traducirAMensaje(datos);
        switch (m.getTipo()) {
            case REGISTRAR_JUGADOR ->
                juego.jugadorRegistrado(m.getIdJugador(), ipOrigen, (RegistroDTO) m.getContenido());
            case MARCAR_CASILLA ->
                juego.casillaMarcadaRecibida(m.getIdJugador(), (CasillaDTO) m.getContenido());
            case RECLAMAR_JUGADA ->
                juego.jugadaReclamadaRecibida(m.getIdJugador(), (JugadaDTO) m.getContenido());
            default -> {
            }
        }
    }
}
