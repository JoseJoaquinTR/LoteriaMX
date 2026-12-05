package com.itson.cliente.casosuso;

/**
 * Lo que ve quien arma la aplicacion: los dos puertos de entrada (vista y red)
 * y las conexiones que se hacen despues de crear los demas objetos.
 */
public interface ICasoUsoCliente extends ICasoUso, IJugarPartida {

    void setEmisorRed(IEmisorRed emisorRed);

    void setObservador(IObservadorPartida observador);
}
