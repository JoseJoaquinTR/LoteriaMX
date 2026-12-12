package com.itson.griton.casosuso;

import com.itson.protocolo.dto.ListaTablerosDTO;
import com.itson.protocolo.dto.Mensaje;
import com.itson.protocolo.dto.TableroDTO;
import com.itson.protocolo.mensajes.TipoMensaje;
import com.itson.servidor.dominio.EstadoPartida;
import com.itson.servidor.dominio.IPartida;

public class CasoUsoIniciarPartida implements IIniciarPartidaGriton {

    private static final int ID_GRITON = -1;

    private final IPartida partida;
    private IEmisorRedServidor emisor;

    public CasoUsoIniciarPartida(IPartida partida) {
        this.partida = partida;
    }

    public void setEmisor(IEmisorRedServidor emisor) {
        this.emisor = emisor;
    }

    @Override
    public synchronized void tablerosDisponiblesSolicitados(int idJugador) {
        ListaTablerosDTO lista = MapeadorDTO.aListaTableros(partida.obtenerTablerosDisponibles());
        emisor.enviarA(new Mensaje(TipoMensaje.TABLEROS_DISPONIBLES, ID_GRITON, lista), idJugador);
    }

    @Override
    public synchronized void tableroElegido(int idJugador, TableroDTO tablero) {
        if (!partida.asignarTablero(idJugador, tablero.idTablero())) {
            emisor.enviarA(new Mensaje(TipoMensaje.TABLERO_OCUPADO, ID_GRITON, tablero), idJugador);
            return;
        }
        emisor.enviarA(new Mensaje(TipoMensaje.TABLERO_ASIGNADO, ID_GRITON, tablero), idJugador);
        if (!partida.todosTienenTablero()) {
            emisor.enviarA(new Mensaje(TipoMensaje.ESPERAR_JUGADORES, ID_GRITON, null), idJugador);
            return;
        }
        iniciarPartida();
    }

    @Override
    public synchronized void jugadorSalio() {
        if (partida.isSolicitudAceptada() && partida.getEstado() == EstadoPartida.ESPERA && partida.todosTienenTablero()) {
            iniciarPartida();
        }
    }

    private void iniciarPartida() {
        partida.barajar();
        partida.definirOrdenTurnos();
        emisor.enviarATodos(new Mensaje(TipoMensaje.INICIAR_PARTIDA, ID_GRITON, null));
    }
}
