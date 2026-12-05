package com.itson.cliente.dominio;

class Carta {

    private final int numero;
    private final String nombre;
    private final String imagen;

    Carta(int numero, String nombre, String imagen) {
        this.numero = numero;
        this.nombre = nombre;
        this.imagen = imagen;
    }

    boolean esLaMisma(Carta otra) {
        return numero == otra.numero;
    }

    int getNumero() {
        return numero;
    }

    String getNombre() {
        return nombre;
    }

    String getImagen() {
        return imagen;
    }
}
