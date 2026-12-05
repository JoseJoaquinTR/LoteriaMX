package com.itson.servidor.dominio;

/**
 * Lo que los casos de uso necesitan saber de un jugador para escribirle.
 */
public record Destinatario(int id, String ip, int puerto) {
}
