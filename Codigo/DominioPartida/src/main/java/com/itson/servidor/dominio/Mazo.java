package com.itson.servidor.dominio;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * El mazo es una pila: se baraja al crearlo y las cartas solo se sacan por
 * arriba. Cuando se acaba, sacarCarta() regresa null.
 */
class Mazo {

    private final Deque<Carta> pila = new ArrayDeque<>();

    Mazo() {
        barajar();
    }

    void barajar() {
        List<Carta> cartas = new ArrayList<>();
        for (int numero = 1; numero <= CatalogoCartas.NOMBRES.length; numero++) {
            cartas.add(CatalogoCartas.carta(numero));
        }
        Collections.shuffle(cartas);
        pila.clear();
        for (Carta carta : cartas) {
            pila.push(carta);
        }
    }

    Carta sacarCarta() {
        return pila.poll();
    }
}
