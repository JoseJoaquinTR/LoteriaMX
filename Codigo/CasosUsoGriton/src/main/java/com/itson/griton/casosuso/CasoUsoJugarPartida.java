package com.itson.griton.casosuso;

import com.itson.protocolo.dto.CartaDTO;
import com.itson.protocolo.dto.CasillaDTO;
import com.itson.protocolo.dto.JugadaDTO;
import com.itson.protocolo.dto.Mensaje;
import com.itson.protocolo.dto.RegistroDTO;
import com.itson.protocolo.mensajes.TipoMensaje;
import com.itson.servidor.dominio.Carta;
import com.itson.servidor.dominio.IPartida;
import com.itson.servidor.dominio.TipoJugada;

/**
 * Caso de uso Jugar partida del Griton. No tiene hilos ni temporizador: quien
 * lo maneja (AppServidor) decide cada cuanto pedir la siguiente carta.
 */
class CasoUsoJugarPartida implements ICasoUsoGriton {

    private static final int ID_GRITON = -1;

    private final IPartida partida;
    private IEmisorRedServidor emisor;

    CasoUsoJugarPartida(IPartida partida) {
        this.partida = partida;
    }

    @Override
    public void setEmisor(IEmisorRedServidor emisor) {
        this.emisor = emisor;
    }

    @Override
    public boolean gritarCarta() {
        Carta carta = partida.gritarCarta();
        if (carta == null) {
            emisor.enviarATodos(new Mensaje(TipoMensaje.FIN_MAZO, ID_GRITON, null));
            return false;
        }
        CartaDTO dto = new CartaDTO(carta.getNumero(), carta.getNombre(), carta.getImagen());
        emisor.enviarATodos(new Mensaje(TipoMensaje.CARTA_CANTADA, ID_GRITON, dto));
        return true;
    }

    @Override
    public void jugadorRegistrado(int idJugador, RegistroDTO registro) {
        partida.registrarJugador(idJugador, registro.nombre(), registro.avatar());
    }

    @Override
    public void casillaMarcadaRecibida(int idJugador, CasillaDTO casilla) {
        partida.registrarMarca(idJugador, casilla.fila(), casilla.columna());
        emisor.enviarATodosExcepto(new Mensaje(TipoMensaje.MARCAR_CASILLA, idJugador, casilla), idJugador);
    }

    @Override
    public void jugadaReclamadaRecibida(int idJugador, JugadaDTO jugada) {
        partida.registrarJugada(idJugador, TipoJugada.valueOf(jugada.tipo()));
        emisor.enviarATodosExcepto(new Mensaje(TipoMensaje.RECLAMAR_JUGADA, idJugador, jugada), idJugador);
    }

    @Override
    public boolean hayJugadores() {
        return partida.hayJugadores();
    }
}
