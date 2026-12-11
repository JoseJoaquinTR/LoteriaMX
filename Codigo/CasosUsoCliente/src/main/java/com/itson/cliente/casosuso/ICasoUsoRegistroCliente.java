package com.itson.cliente.casosuso;

// Lo que conecta quien arma la aplicacion.
public interface ICasoUsoRegistroCliente extends ICasoUsoRegistro, IRegistrarJugador {

    void setEmisor(IEmisorRed emisor);

    void setObservador(IObservadorRegistro observador);
}
