package com.itson.cliente.dominio;

import java.util.Map;

/**
 * Implementacion de la fachada. No tiene reglas de negocio: cada operacion se
 * delega al Jugador o al HistorialCartas, que son los que tienen los datos.
 */
class DominioCliente implements IDominio {

    private HistorialCartas historial = new HistorialCartas();
    private Jugador jugadorLocal;

    @Override
    public JugadorInfo crearJugadorLocal(int id, String nombre, String avatar) {
        jugadorLocal = Jugador.crear(id, nombre, avatar);
        return jugadorLocal.aInfo();
    }

    @Override
    public boolean validarTableroSeleccionado(int[] numerosCartas) {
        return Tablero.esValido(numerosCartas);
    }

    @Override
    public JugadorInfo asignarTablero(int[] numerosCartas) {
        jugadorLocal.asignarTablero(Tablero.deNumeros(numerosCartas));
        return jugadorLocal.aInfo();
    }

    @Override
    public void guardarCartaHistorial(int numero, String nombre, String imagen) {
        historial.agregarCarta(new Carta(numero, nombre, imagen));
    }

    @Override
    public boolean marcarCasilla(int fila, int columna) {
        return jugadorLocal.marcarCasilla(fila, columna, historial);
    }

    @Override
    public ResultadoJugada reclamarJugada(TipoJugada tipo) {
        return jugadorLocal.reclamarJugada(tipo);
    }

    @Override
    public void registrarJugadaDeOtro(TipoJugada tipo) {
        jugadorLocal.registrarJugadaDeOtro(tipo);
    }

    @Override
    public String validarDatosRegistro(String nombre, String avatar) {
        return Jugador.validarDatos(nombre, avatar);
    }

    @Override
    public String validarConfiguracion(int numJugadores, Map<TipoJugada, Integer> puntajes) {
        return Partida.validarConfiguracion(numJugadores, puntajes);
    }

    @Override
    public void reiniciarPartida() {
        historial = new HistorialCartas();
        if (jugadorLocal != null) {
            JugadorInfo info = jugadorLocal.aInfo();
            jugadorLocal = Jugador.crear(info.id(), info.nombre(), info.avatar());
        }
    }
}
