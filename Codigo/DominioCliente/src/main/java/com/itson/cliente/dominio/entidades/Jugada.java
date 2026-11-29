package com.itson.cliente.dominio.entidades;

import com.itson.cliente.dominio.enums.TipoJugada;
import java.io.Serializable;

public class Jugada implements Serializable {

    private final TipoJugada tipo;
    private boolean valida;
    private boolean disponible = true;

    public Jugada(TipoJugada tipo) {
        this.tipo = tipo;
    }

    public boolean validarJugada(Tablero tablero) {
        valida = switch (tipo) {
            case LLENA ->
                todasMarcadas(tablero, todasLasCasillas());
            case CHORRO ->
                hayChorro(tablero);
            case CUATRO_ESQUINAS ->
                todasMarcadas(tablero, new int[][]{{0, 0}, {0, 3}, {3, 0}, {3, 3}});
            case CENTRO ->
                todasMarcadas(tablero, new int[][]{{1, 1}, {1, 2}, {2, 1}, {2, 2}});
        };
        return valida;
    }

    public void marcarJugada() {
        disponible = false;
    }

    private boolean hayChorro(Tablero tablero) {
        int[][] diagonal = new int[4][2];
        int[][] diagonalInversa = new int[4][2];
        for (int i = 0; i < 4; i++) {
            int[][] fila = new int[4][2];
            int[][] columna = new int[4][2];
            for (int j = 0; j < 4; j++) {
                fila[j] = new int[]{i, j};
                columna[j] = new int[]{j, i};
            }
            if (todasMarcadas(tablero, fila) || todasMarcadas(tablero, columna)) {
                return true;
            }
            diagonal[i] = new int[]{i, i};
            diagonalInversa[i] = new int[]{i, 3 - i};
        }
        return todasMarcadas(tablero, diagonal) || todasMarcadas(tablero, diagonalInversa);
    }

    private int[][] todasLasCasillas() {
        int[][] posiciones = new int[16][2];
        int i = 0;
        for (int f = 0; f < 4; f++) {
            for (int c = 0; c < 4; c++) {
                posiciones[i][0] = f;
                posiciones[i][1] = c;
                i++;
            }
        }
        return posiciones;
    }

    private boolean todasMarcadas(Tablero tablero, int[][] posiciones) {
        for (int[] p : posiciones) {
            if (!tablero.buscarCasilla(p[0], p[1]).estaMarcada()) {
                return false;
            }
        }
        return true;
    }

    public TipoJugada getTipo() {
        return tipo;
    }

    public boolean isValida() {
        return valida;
    }

    public boolean isDisponible() {
        return disponible;
    }
}
