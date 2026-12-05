package com.itson.componentecomunicacion;

/**
 * Fabrica del lado de envio: crea el Dispatcher y le inyecta por setter la unica
 * instancia de ClienteTCP como observador. Quien la usa solo recibe IDispatcher.
 */
public final class DispatcherFactory {

    private DispatcherFactory() {
    }

    public static IDispatcher crear() {
        Dispatcher dispatcher = new Dispatcher();
        dispatcher.setObservadorEnvio(ClienteTCP.getInstance());
        return dispatcher;
    }
}
