package com.itson.componentecomunicacion;

/**
 * Sujeto de la recepcion (patron Observer). ServidorTCP le entrega lo que llega
 * y el Receptor se lo notifica al observador (IReceptorExterno). No tiene hilo:
 * el unico hilo del lado de la recepcion es el de ServidorTCP.
 */
class Receptor {

    private IReceptorExterno receptorExterno;

    void setReceptorExterno(IReceptorExterno receptorExterno) {
        this.receptorExterno = receptorExterno;
    }

    void notificar(byte[] datos, String ipOrigen) {
        if (receptorExterno == null) {
            throw new IllegalStateException("No se ha configurado el receptor externo");
        }
        try {
            receptorExterno.recibir(datos, ipOrigen);
        } catch (RuntimeException e) {
            // Un error de la aplicacion no debe tirar el hilo que acepta conexiones
            System.err.println("Error al entregar datos de " + ipOrigen + ": " + e.getMessage());
        }
    }
}
