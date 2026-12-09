package com.itson.griton.casosuso;

// Lo que el ensamblador conecta del caso de uso Solicitar inicio.
public interface ICasoUsoSolicitarInicioGriton extends ISolicitarInicioGriton {

    void setEmisor(IEmisorRedServidor emisor);

    void setObservador(IObservadorInicio observador);
}
