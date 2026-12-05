package com.itson.adaptadorred.servidor;

import com.itson.componentecomunicacion.IReceptorExterno;
import com.itson.griton.casosuso.IJuegoGriton;
import com.itson.protocolo.dto.CasillaDTO;
import com.itson.protocolo.dto.JugadaDTO;
import com.itson.protocolo.dto.Mensaje;
import com.itson.protocolo.dto.RegistroDTO;
import com.itson.protocolo.traduccion.TraductorMensajes;

public class ReceptorRedServidor implements IReceptorExterno {

    private final TraductorMensajes traductor = new TraductorMensajes();
    private IJuegoGriton juego;
    private EmisorRedServidor emisor;

    public void setJuego(IJuegoGriton juego) {
        this.juego = juego;
    }

    public void setEmisor(EmisorRedServidor emisor) {
        this.emisor = emisor;
    }

    @Override
    public void recibir(byte[] datos, String ipOrigen) {
        Mensaje m = traductor.traducirAMensaje(datos);
        switch (m.getTipo()) {
            case REGISTRAR_JUGADOR -> {
                emisor.registrarIp(m.getIdJugador(), ipOrigen);
                juego.jugadorRegistrado(m.getIdJugador(), (RegistroDTO) m.getContenido());
            }
            case MARCAR_CASILLA ->
                juego.casillaMarcadaRecibida(m.getIdJugador(), (CasillaDTO) m.getContenido());
            case RECLAMAR_JUGADA ->
                juego.jugadaReclamadaRecibida(m.getIdJugador(), (JugadaDTO) m.getContenido());
            default -> {
            }
        }
    }
}
