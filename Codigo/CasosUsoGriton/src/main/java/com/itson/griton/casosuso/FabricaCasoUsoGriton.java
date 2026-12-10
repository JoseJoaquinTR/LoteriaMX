package com.itson.griton.casosuso;

import com.itson.servidor.dominio.IPartida;

/**
 * Unica forma de obtener el caso de uso desde fuera del componente.
 */
public final class FabricaCasoUsoGriton {

    private FabricaCasoUsoGriton() {
    }

    public static ICasoUsoGriton crear(IPartida partida) {
        return new CasoUsoJugarPartida(partida);
    }

    public static ICasoUsoSolicitarInicioGriton crearSolicitarInicio(IPartida partida) {
        return new CasoUsoSolicitarInicio(partida);
    }

    public static ICasoUsoRegistroGriton crearRegistro(IPartida partida) {
        return new CasoUsoRegistroGriton(partida);
    }

    public static IGestionIngreso crearGestionIngreso(IPartida partida, IEmisorRedServidor notificador) {
        return new CasoUsoGestionIngreso(partida, notificador);
    }
}
