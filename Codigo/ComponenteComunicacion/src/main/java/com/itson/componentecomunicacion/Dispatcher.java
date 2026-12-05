package com.itson.componentecomunicacion;

import java.io.IOException;

/**
 * Sujeto del envio (patron Observer). enviar() le avisa directamente al
 * observador (ClienteTCP); no hay hilo propio porque el envio no es
 * concurrente.
 */
class Dispatcher implements IDispatcher {

    private IObservadorEnvio observadorEnvio;

    void setObservadorEnvio(IObservadorEnvio observador) {
        this.observadorEnvio = observador;
    }

    @Override
    public void enviar(byte[] datos, String ip, int puerto) {
        if (datos == null) {
            throw new IllegalArgumentException("Los datos no pueden ser nulos");
        }
        if (observadorEnvio == null) {
            throw new IllegalStateException("No se ha configurado el observador de envio");
        }
        try {
            observadorEnvio.enviar(datos, ip, puerto);
        } catch (IOException e) {
            // Si el destino no responde se descarta ese mensaje y se sigue con los demas
            System.err.println("No se pudo enviar a " + ip + ":" + puerto + ": " + e.getMessage());
        }
    }
}
