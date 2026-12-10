package com.itson.cliente.casosuso;

import com.itson.cliente.dominio.IDominio;

/**
 * Unica forma de obtener el caso de uso desde fuera del componente.
 */
public final class FabricaCasoUsoCliente {

    private FabricaCasoUsoCliente() {
    }

    public static ICasoUsoCliente crear(IDominio dominio) {
        return new CasoUsoJugarPartida(dominio);
    }

    public static ICasoUsoSolicitarInicio crearSolicitarInicio(int idJugador) {
        return new CasoUsoSolicitarInicio(idJugador);
    }

    public static ICasoUsoRegistroCliente crearRegistro(IDominio dominio, int idJugador, int puertoLocal) {
        return new CasoUsoRegistro(dominio, idJugador, puertoLocal);
    }

    public static CasoUsoSolicitarIngreso crearSolicitarIngreso(IDominio dominio, IEmisorRed emisorRed, int idJugador, int puertoLocal) {
        return new CasoUsoSolicitarIngreso(dominio, emisorRed, idJugador, puertoLocal);
    }
}
