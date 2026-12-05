package com.itson.componentecomunicacion;

/**
 * Puerto de entrada del componente. Lo implementa la aplicacion que usa el
 * componente y se le avisa cada vez que llegan bytes, junto con la IP de
 * quien los envio.
 */
public interface IReceptorExterno {

    void recibir(byte[] datos, String ipOrigen);
}
