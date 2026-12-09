package com.itson.cliente.casosuso;

// Lo que el ensamblador conecta del caso de uso Solicitar inicio.
public interface ICasoUsoSolicitarInicio extends ISolicitarInicio {

    void setEmisor(IEmisorRed emisor);

    void setObservador(IObservadorSolicitud observador);
}
