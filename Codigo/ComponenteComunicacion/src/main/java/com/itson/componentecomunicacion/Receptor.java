package com.itson.componentecomunicacion;

import java.util.AbstractMap;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Sujeto de la recepcion (patron Observer). ServidorTCP encola lo que llega y un
 * hilo aparte se lo notifica al observador (IReceptorExterno) uno por uno, asi el
 * servidor sigue aceptando conexiones sin esperar a que la aplicacion procese.
 */
class Receptor {

    // Cada elemento de la cola es (ipOrigen, datos)
    private final BlockingQueue<Map.Entry<String, byte[]>> cola = new LinkedBlockingQueue<>();
    private IReceptorExterno receptorExterno;

    void setReceptorExterno(IReceptorExterno receptorExterno) {
        this.receptorExterno = receptorExterno;
    }

    void encolar(byte[] datos, String ipOrigen) {
        cola.offer(new AbstractMap.SimpleEntry<>(ipOrigen, datos));
    }

    /**
     * Arranca el hilo que notifica al observador.
     */
    void iniciar() {
        if (receptorExterno == null) {
            throw new IllegalStateException("No se ha configurado el receptor externo. Use setReceptorExterno() primero.");
        }
        Thread hilo = new Thread(() -> {
            try {
                while (true) {
                    Map.Entry<String, byte[]> entrega = cola.take();
                    try {
                        receptorExterno.recibir(entrega.getValue(), entrega.getKey());
                    } catch (RuntimeException e) {
                        // Un error de la aplicacion no debe detener la entrega de los demas
                        System.err.println("Error al entregar datos de " + entrega.getKey() + ": " + e.getMessage());
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Receptor");
        hilo.setDaemon(true);
        hilo.start();
    }
}
