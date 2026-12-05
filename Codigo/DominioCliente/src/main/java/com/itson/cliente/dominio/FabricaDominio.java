package com.itson.cliente.dominio;

/**
 * Unica forma de obtener el dominio desde fuera del componente.
 */
public final class FabricaDominio {

    private FabricaDominio() {
    }

    public static IDominio crear() {
        return new DominioCliente();
    }
}
