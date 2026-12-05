package com.itson.cliente.dominio;

import java.util.List;

/**
 * Copia de solo lectura del jugador para que salga del componente.
 */
public record JugadorInfo(int id, String nombre, String avatar, List<CasillaInfo> casillas) {
}
