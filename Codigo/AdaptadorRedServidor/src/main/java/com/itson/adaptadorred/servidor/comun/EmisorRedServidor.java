package com.itson.adaptadorred.servidor.comun;

import com.itson.componentecomunicacion.IDispatcher;
import com.itson.griton.casosuso.INotificadorCartas;
import com.itson.griton.casosuso.conversion.TraductorMensajes;
import com.itson.protocolo.dto.Mensaje;

public class EmisorRedServidor implements INotificadorCartas {

    private final TraductorMensajes traductor = new TraductorMensajes();
    private IDispatcher dispatcher;

    public void setDispatcher(IDispatcher dispatcher) {
        this.dispatcher = dispatcher;
    }

    @Override
    public void notificar(Mensaje m, String ip, int puerto) {
        dispatcher.enviar(traductor.traducirABytes(m), ip, puerto);
    }
}
