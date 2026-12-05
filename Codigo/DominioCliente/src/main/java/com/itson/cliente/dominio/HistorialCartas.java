package com.itson.cliente.dominio;

import java.util.ArrayList;
import java.util.List;

/**
 * Cartas que el Griton ya grito y que este jugador ha recibido.
 */
class HistorialCartas {

    private final List<Carta> cartas = new ArrayList<>();

    void agregarCarta(Carta carta) {
        cartas.add(carta);
    }

    boolean contiene(Carta carta) {
        for (Carta cantada : cartas) {
            if (cantada.esLaMisma(carta)) {
                return true;
            }
        }
        return false;
    }
}
