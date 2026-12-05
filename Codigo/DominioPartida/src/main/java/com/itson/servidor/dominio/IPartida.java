package com.itson.servidor.dominio;

import java.util.List;

/**
 * Puerto del dominio del servidor. Es lo unico que ven los casos de uso: la
 * Partida (raiz del agregado) y sus entidades quedan dentro del componente.
 */
public interface IPartida {

    void registrarJugador(int id, String nombre, String avatar, String ip, int puerto);

    /**
     * Saca la siguiente carta del mazo, la guarda en el historial y la regresa.
     * Regresa null cuando ya no quedan cartas.
     */
    Carta gritarCarta();

    void registrarMarca(int idJugador, int fila, int columna);

    void registrarJugada(int idJugador, TipoJugada tipo);

    List<Destinatario> getDestinatarios(int idExcluido);

    boolean hayJugadores();

    EstadoPartida getEstado();
}
