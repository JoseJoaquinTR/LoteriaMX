package com.itson.cliente.dominio.reglas;

import com.itson.cliente.dominio.entidades.Carta;
import com.itson.cliente.dominio.entidades.Casilla;
import com.itson.cliente.dominio.entidades.Jugada;
import com.itson.cliente.dominio.entidades.Jugador;
import com.itson.cliente.dominio.entidades.Tablero;
import com.itson.cliente.dominio.enums.ResultadoJugada;
import com.itson.cliente.dominio.enums.TipoJugada;
import java.util.ArrayList;
import java.util.List;

public class DominioLoteria implements IDominio {

    private final List<Carta> historial = new ArrayList<>();
    private Jugador jugadorLocal;
    private Tablero tablero;

    @Override
    public void setJugadorLocal(Jugador jugadorLocal) {
        this.jugadorLocal = jugadorLocal;
        this.tablero = jugadorLocal.getTablero();
    }

    @Override
    public void guardarCartaHistorial(Carta carta) {
        agregarAlHistorial(carta);
    }

    private void agregarAlHistorial(Carta carta) {
        historial.add(carta);
    }

    @Override
    public boolean validarMarca(Casilla casilla) {
        return verificarCasillaCorrecta(casilla) && verificarCasillaDisponible(casilla);
    }

    @Override
    public ResultadoJugada validarMarca(TipoJugada tipo) {
        Jugada jugada = jugadorLocal.getPuntaje().getJugada(tipo);
        if (!validarDisponibilidadJugada(jugada)) {
            return ResultadoJugada.NO_DISPONIBLE;
        }
        if (!validarJugada(jugada)) {
            return ResultadoJugada.NO_VALIDA;
        }
        return ResultadoJugada.VALIDA;
    }

    public boolean verificarCasillaCorrecta(Casilla casilla) {
        Casilla propia = tablero.buscarCasilla(casilla.getFila(), casilla.getColumna());
        for (Carta carta : historial) {
            if (carta.getNumero() == propia.getCarta().getNumero()) {
                return true;
            }
        }
        return false;
    }

    public boolean verificarCasillaDisponible(Casilla casilla) {
        return tablero.buscarCasilla(casilla.getFila(), casilla.getColumna()).estaDisponible();
    }

    public boolean validarDisponibilidadJugada(Jugada jugada) {
        return jugada.isDisponible();
    }

    public boolean validarJugada(Jugada jugada) {
        return jugada.validarJugada(tablero);
    }

    @Override
    public void aplicarMarca(Casilla casilla) {
        tablero.marcarCasilla(casilla);
    }

    @Override
    public void aplicarMarca(TipoJugada tipo) {
        jugadorLocal.getPuntaje().getJugada(tipo).marcarJugada();
    }
}
