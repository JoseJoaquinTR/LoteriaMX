package mvcjugarpartida.controlador;

import com.itson.cliente.casosuso.dto.CasillaJuegoDTO;
import com.itson.cliente.casosuso.dto.TipoJugadaDTO;
import mvcjugarpartida.modelo.ModeloPartida;

public class Controlador {

    private final ModeloPartida modelo;

    public Controlador(ModeloPartida modelo) {
        this.modelo = modelo;
    }

    public void casillaSeleccionada(CasillaJuegoDTO casilla) {
        modelo.marcarCasilla(casilla);
    }

    public void marcarJugada(TipoJugadaDTO tipo) {
        modelo.marcarJugada(tipo);
    }
}
