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

    private static final String[] NOMBRES_CARTAS = {
        "El Gallo", "El Diablito", "La Dama", "El Catrin", "El Paraguas", "La Sirena",
        "La Escalera", "La Botella", "El Barril", "El Arbol", "El Melon", "El Valiente",
        "El Gorrito", "La Muerte", "La Pera", "La Bandera", "El Bandolon", "El Violoncello",
        "La Garza", "El Pajaro", "La Mano", "La Bota", "La Luna", "El Cotorro",
        "El Borracho", "El Negrito", "El Corazon", "La Sandia", "El Tambor", "El Camaron",
        "Las Jaras", "El Musico", "La Arana", "El Soldado", "La Estrella", "El Cazo",
        "El Mundo", "El Apache", "El Nopal", "El Alacran", "La Rosa", "La Calavera",
        "La Campana", "El Cantarito", "El Venado", "El Sol", "La Corona", "La Chalupa",
        "El Pino", "El Pescado", "La Palma", "La Maceta", "El Arpa", "La Rana"};

    private final Deque<Carta> pila = new ArrayDeque<>();

    Mazo() {
        List<Carta> cartas = new ArrayList<>();
        for (int i = 0; i < NOMBRES_CARTAS.length; i++) {
            cartas.add(new Carta(i + 1, NOMBRES_CARTAS[i], null));
        }
        Collections.shuffle(cartas);
        for (Carta carta : cartas) {
            pila.push(carta);
        }
    }

    Carta sacarCarta() {
        return pila.poll();
    }
}
