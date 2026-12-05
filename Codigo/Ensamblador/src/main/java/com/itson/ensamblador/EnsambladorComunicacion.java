package com.itson.ensamblador;

import com.itson.componentecomunicacion.DispatcherFactory;
import com.itson.componentecomunicacion.IDispatcher;
import com.itson.componentecomunicacion.IReceptorExterno;
import com.itson.componentecomunicacion.ReceptorFactory;
import java.io.IOException;

/**
 * Arma una instancia del componente de comunicacion. Quien lo usa solo conoce
 * IDispatcher (para enviar) e IReceptorExterno (para recibir).
 */
public final class EnsambladorComunicacion {

    private EnsambladorComunicacion() {
    }

    public static IDispatcher ensamblar(int puertoLocal, IReceptorExterno receptorExterno) throws IOException {
        ReceptorFactory.crear(puertoLocal, receptorExterno);
        return DispatcherFactory.crear();
    }
}
