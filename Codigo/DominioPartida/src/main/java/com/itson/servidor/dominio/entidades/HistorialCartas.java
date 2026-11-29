package com.itson.servidor.dominio.entidades;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HistorialCartas {

    private final List<Carta> cartas = new ArrayList<>();

    public void agregarCarta(Carta carta) {
        cartas.add(carta);
    }

    public List<Carta> getCartas() {
        return Collections.unmodifiableList(cartas);
    }
}
