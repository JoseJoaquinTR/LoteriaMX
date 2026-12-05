package com.itson.cliente.dominio;

/**
 * Una jugada que se puede reclamar una sola vez (Llena, Chorro, Cuatro
 * esquinas o Centro). Sabe cuando esta completa en un tablero.
 */
class Jugada {

    private final TipoJugada tipo;
    private boolean disponible = true;

    Jugada(TipoJugada tipo) {
        this.tipo = tipo;
    }

    boolean validarJugada(Tablero tablero) {
        return switch (tipo) {
            case LLENA ->
                tablero.todasMarcadas(todasLasCasillas());
            case CHORRO ->
                hayChorro(tablero);
            case CUATRO_ESQUINAS ->
                tablero.todasMarcadas(new int[][]{{0, 0}, {0, 3}, {3, 0}, {3, 3}});
            case CENTRO ->
                tablero.todasMarcadas(new int[][]{{1, 1}, {1, 2}, {2, 1}, {2, 2}});
        };
    }

    void marcarJugada() {
        disponible = false;
    }

    boolean isDisponible() {
        return disponible;
    }

    private boolean hayChorro(Tablero tablero) {
        int ultimo = Tablero.LADO - 1;
        int[][] diagonal = new int[Tablero.LADO][2];
        int[][] diagonalInversa = new int[Tablero.LADO][2];
        for (int i = 0; i < Tablero.LADO; i++) {
            int[][] fila = new int[Tablero.LADO][2];
            int[][] columna = new int[Tablero.LADO][2];
            for (int j = 0; j < Tablero.LADO; j++) {
                fila[j] = new int[]{i, j};
                columna[j] = new int[]{j, i};
            }
            if (tablero.todasMarcadas(fila) || tablero.todasMarcadas(columna)) {
                return true;
            }
            diagonal[i] = new int[]{i, i};
            diagonalInversa[i] = new int[]{i, ultimo - i};
        }
        return tablero.todasMarcadas(diagonal) || tablero.todasMarcadas(diagonalInversa);
    }

    private int[][] todasLasCasillas() {
        int[][] posiciones = new int[Tablero.LADO * Tablero.LADO][2];
        int i = 0;
        for (int f = 0; f < Tablero.LADO; f++) {
            for (int c = 0; c < Tablero.LADO; c++) {
                posiciones[i++] = new int[]{f, c};
            }
        }
        return posiciones;
    }
}
