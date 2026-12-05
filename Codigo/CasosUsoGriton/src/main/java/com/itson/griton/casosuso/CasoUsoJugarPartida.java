package com.itson.griton.casosuso;

import com.itson.protocolo.dto.CasillaDTO;
import com.itson.protocolo.dto.JugadaDTO;
import com.itson.protocolo.dto.Mensaje;
import com.itson.protocolo.dto.RegistroDTO;
import com.itson.protocolo.mensajes.TipoMensaje;
import com.itson.servidor.dominio.Carta;
import com.itson.servidor.dominio.IPartida;

/**
 * Caso de uso Jugar partida del Griton. No tiene hilos ni temporizador: quien
 * lo maneja (AppServidor) decide cada cuanto pedir la siguiente carta. Tampoco
 * tiene reglas del juego: las decide la Partida.
 */
class CasoUsoJugarPartida implements ICasoUsoGriton {

    private static final int ID_GRITON = -1;

    private final IPartida partida;
    private IEmisorRedServidor emisor;
    private boolean resultadoEnviado;

    CasoUsoJugarPartida(IPartida partida) {
        this.partida = partida;
    }

    @Override
    public void setEmisor(IEmisorRedServidor emisor) {
        this.emisor = emisor;
    }

    @Override
    public void jugadorRegistrado(int idJugador, RegistroDTO registro) {
        try {
            partida.registrarJugador(idJugador, registro.nombre(), registro.avatar(), MapeadorDTO.aNumeros(registro.tablero()));
        } catch (IllegalArgumentException e) {
            // Un tablero mal formado no se registra: ese jugador no entra a la partida.
        }
    }

    @Override
    public void iniciarJuego() {
        emisor.enviarATodos(new Mensaje(TipoMensaje.INICIO_JUEGO, ID_GRITON, MapeadorDTO.aDTO(partida.getJugadores())));
    }

    @Override
    public boolean gritarCarta() {
        Carta carta = partida.gritarCarta();
        if (carta == null) {
            enviarResultado();
            return false;
        }
        emisor.enviarATodos(new Mensaje(TipoMensaje.CARTA_CANTADA, ID_GRITON, MapeadorDTO.aDTO(carta)));
        return true;
    }

    @Override
    public void casillaMarcadaRecibida(int idJugador, CasillaDTO casilla) {
        partida.registrarMarca(idJugador, casilla.fila(), casilla.columna());
        emisor.enviarATodosExcepto(new Mensaje(TipoMensaje.MARCAR_CASILLA, idJugador, casilla), idJugador);
    }

    @Override
    public void jugadaReclamadaRecibida(int idJugador, JugadaDTO jugada) {
        if (!partida.registrarJugada(idJugador, MapeadorDTO.aTipoJugada(jugada.tipo()))) {
            emisor.enviarA(new Mensaje(TipoMensaje.JUGADA_RECHAZADA, idJugador, jugada), idJugador);
            return;
        }
        emisor.enviarATodosExcepto(new Mensaje(TipoMensaje.RECLAMAR_JUGADA, idJugador, jugada), idJugador);
        if (partida.estaTerminada()) {
            enviarResultado();
        }
    }

    @Override
    public boolean hayJugadores() {
        return partida.hayJugadores();
    }

    /**
     * Avisa a todos quien gano y la tabla de posiciones, una sola vez.
     */
    private synchronized void enviarResultado() {
        if (resultadoEnviado) {
            return;
        }
        resultadoEnviado = true;
        emisor.enviarATodos(new Mensaje(TipoMensaje.FIN_PARTIDA, ID_GRITON, MapeadorDTO.aDTO(partida.getResultado())));
    }
}
