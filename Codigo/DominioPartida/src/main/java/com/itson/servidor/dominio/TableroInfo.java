package com.itson.servidor.dominio;

import java.util.List;

public record TableroInfo(int idTablero, List<Integer> numerosCartas) {

    public TableroInfo {
        numerosCartas = List.copyOf(numerosCartas);
    }
}
