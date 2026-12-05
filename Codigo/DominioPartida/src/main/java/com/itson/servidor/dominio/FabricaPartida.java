package com.itson.servidor.dominio;

/**
 * Unica forma de obtener una partida desde fuera del componente. Solo hay una
 * partida por servidor.
 */
public final class FabricaPartida {

    private FabricaPartida() {
    }

    public static IPartida crear() {
        return new Partida();
    }
}
