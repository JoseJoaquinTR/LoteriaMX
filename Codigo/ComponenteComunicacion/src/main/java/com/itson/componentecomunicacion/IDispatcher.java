package com.itson.componentecomunicacion;

/**
 * Puerto de salida del componente: la aplicacion lo usa para mandar bytes a
 * una IP y puerto.
 */
public interface IDispatcher {

    void enviar(byte[] datos, String ip, int puerto);
}
