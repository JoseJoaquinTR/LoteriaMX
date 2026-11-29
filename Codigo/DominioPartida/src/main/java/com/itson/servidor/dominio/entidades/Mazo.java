package com.itson.servidor.dominio.entidades;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Mazo {

    public static final String[] NOMBRES_CARTAS = {
        "El Gallo", "El Diablito", "La Dama", "El Catrin", "El Paraguas", "La Sirena",
        "La Escalera", "La Botella", "El Barril", "El Arbol", "El Melon", "El Valiente",
        "El Gorrito", "La Muerte", "La Pera", "La Bandera", "El Bandolon", "El Violoncello",
        "La Garza", "El Pajaro", "La Mano", "La Bota", "La Luna", "El Cotorro",
        "El Borracho", "El Negrito", "El Corazon", "La Sandia", "El Tambor", "El Camaron",
        "Las Jaras", "El Musico", "La Arana", "El Soldado", "La Estrella", "El Cazo",
        "El Mundo", "El Apache", "El Nopal", "El Alacran", "La Rosa", "La Calavera",
        "La Campana", "El Cantarito", "El Venado", "El Sol", "La Corona", "La Chalupa",
        "El Pino", "El Pescado", "La Palma", "La Maceta", "El Arpa", "La Rana"};

    private final List<Carta> cartas = new ArrayList<>();
    private int indice = 0;

    public Mazo() {
        for (int i = 0; i < NOMBRES_CARTAS.length; i++) {
            cartas.add(new Carta(i + 1, NOMBRES_CARTAS[i], null));
        }
        Collections.shuffle(cartas);
    }

    public boolean hayDisponibles() {
        return indice < cartas.size();
    }

    public Carta sacarCarta() {
        if (!hayDisponibles()) {
            return null;
        }
        return extraerCarta();
    }

    private Carta extraerCarta() {
        Carta carta = cartas.get(indice++);
        carta.marcarNoDisponible();
        return carta;
    }
}
