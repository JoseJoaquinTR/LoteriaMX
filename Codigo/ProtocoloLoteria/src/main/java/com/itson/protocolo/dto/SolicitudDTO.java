package com.itson.protocolo.dto;

import java.io.Serializable;

// Avance de la solicitud de inicio, o la respuesta de un jugador.
public class SolicitudDTO implements Serializable {

    private final int aceptados;
    private final int total;
    private final boolean acepta;

    public SolicitudDTO(int aceptados, int total, boolean acepta) {
        this.aceptados = aceptados;
        this.total = total;
        this.acepta = acepta;
    }

    public int getAceptados() {
        return aceptados;
    }

    public int getTotal() {
        return total;
    }

    public boolean isAcepta() {
        return acepta;
    }
}
