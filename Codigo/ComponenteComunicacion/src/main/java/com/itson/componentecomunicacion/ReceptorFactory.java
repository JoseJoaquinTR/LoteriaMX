package com.itson.componentecomunicacion;

import java.io.IOException;

/**
 * Fabrica del lado de recepcion: arma Receptor y ServidorTCP, conecta al
 * observador externo y deja el puerto escuchando.
 */
public final class ReceptorFactory {

    private ReceptorFactory() {
    }

    public static void crear(int puertoLocal, IReceptorExterno receptorExterno) throws IOException {
        Receptor receptor = new Receptor();
        receptor.setReceptorExterno(receptorExterno);
        receptor.iniciar();

        ServidorTCP servidorTCP = new ServidorTCP();
        servidorTCP.setPuerto(puertoLocal);
        servidorTCP.setReceptor(receptor);
        servidorTCP.iniciar();
    }
}
