package com.itson.servidor.dominio.entidades;

public class Carta {

    private final int numero;
    private final String nombre;
    private final String imagen;
    private boolean disponible = true;

    public Carta(int numero, String nombre, String imagen) {
        this.numero = numero;
        this.nombre = nombre;
        this.imagen = imagen;
    }

    public void marcarNoDisponible() {
        disponible = false;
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

    public boolean isDisponible() {
        return disponible;
    }
}
