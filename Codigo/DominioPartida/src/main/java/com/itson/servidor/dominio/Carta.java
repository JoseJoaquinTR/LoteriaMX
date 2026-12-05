package com.itson.servidor.dominio;

/**
 * Carta de la loteria. Es inmutable, por eso puede salir del componente.
 */
public final class Carta {

    private final int numero;
    private final String nombre;
    private final String imagen;

    Carta(int numero, String nombre, String imagen) {
        this.numero = numero;
        this.nombre = nombre;
        this.imagen = imagen;
    }

    public int getNumero() {
        return numero;
    }

    public String getNombre() {
        return nombre;
    }

    public String getImagen() {
        return imagen;
    }
}
