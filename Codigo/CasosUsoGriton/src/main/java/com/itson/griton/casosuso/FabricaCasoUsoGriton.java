package com.itson.griton.casosuso;

import com.itson.servidor.dominio.IPartida;

/**
 * Unica forma de obtener el caso de uso desde fuera del componente.
 */
public final class FabricaCasoUsoGriton {

    private FabricaCasoUsoGriton() {
    }

    public static ICasoUsoGriton crear(IPartida partida, int intervaloSegundos) {
        return new CasoUsoJugarPartida(partida, intervaloSegundos);
    }
}
