package com.itson.griton.casosuso;

/**
 * Lo que necesita quien arma el caso de uso (el ensamblado de la aplicacion):
 * ademas del puerto de entrada, poder conectar la salida y detener el juego.
 */
public interface ICasoUsoGriton extends IJuegoGriton {

    void setNotificador(INotificadorCartas notificador);

    void detener();
}
