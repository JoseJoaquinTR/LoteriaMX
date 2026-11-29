package com.itson.protocolo.dto;

import com.itson.protocolo.mensajes.TipoMensaje;
import java.io.Serializable;

public class Mensaje implements Serializable {

    private final TipoMensaje tipo;
    private final int idJugador;
    private final Serializable contenido;

    public Mensaje(TipoMensaje tipo, int idJugador, Serializable contenido) {
        this.tipo = tipo;
        this.idJugador = idJugador;
        this.contenido = contenido;
    }

    public TipoMensaje getTipo() {
        return tipo;
    }

    public int getIdJugador() {
        return idJugador;
    }

    public Serializable getContenido() {
        return contenido;
    }
}
