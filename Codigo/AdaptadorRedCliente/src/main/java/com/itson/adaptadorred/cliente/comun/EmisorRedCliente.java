package com.itson.adaptadorred.cliente.comun;

import com.itson.cliente.casosuso.IEmisorRed;
import com.itson.cliente.casosuso.conversion.TraductorMensajes;
import com.itson.componentecomunicacion.IDispatcher;
import com.itson.protocolo.dto.Mensaje;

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
