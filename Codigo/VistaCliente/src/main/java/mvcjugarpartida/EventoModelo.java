package mvcjugarpartida;

/**
 * Indica a la vista que fue lo que cambio en el modelo cuando recibe update().
 */
public enum EventoModelo {
    CARTA_GRITADA,
    CASILLA_MARCADA,
    JUGADA_MARCADA,
    TABLERO_REMOTO,
    MENSAJE,
    FIN_PARTIDA,
    JUEGO_INICIADO
}
