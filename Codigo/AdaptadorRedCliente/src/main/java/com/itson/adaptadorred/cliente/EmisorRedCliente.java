package com.itson.adaptadorred.cliente;

import com.itson.cliente.casosuso.IEmisorRed;
import com.itson.componentecomunicacion.IDispatcher;
import com.itson.protocolo.dto.Mensaje;
import com.itson.protocolo.traduccion.TraductorMensajes;

public class EmisorRedCliente implements IEmisorRed {

    private final TraductorMensajes traductor = new TraductorMensajes();
    private IDispatcher dispatcher;
    private String ipServidor;
    private int puerto;

    public void setDispatcher(IDispatcher dispatcher) {
        this.dispatcher = dispatcher;
    }

    public void setIpServidor(String ipServidor) {
        this.ipServidor = ipServidor;
    }

    public void setPuerto(int puerto) {
        this.puerto = puerto;
    }

    @Override
    public void enviar(Mensaje m) {
        dispatcher.enviar(traductor.traducirABytes(m), ipServidor, puerto);
    }
}
