package com.itson.servidor.dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Cartas que ya se gritaron, en orden.
 */
class HistorialCartas {

    private final List<Carta> cartas = new ArrayList<>();

    void agregarCarta(Carta carta) {
        cartas.add(carta);
    }

    List<Carta> getCartas() {
        return Collections.unmodifiableList(cartas);
    }
}
