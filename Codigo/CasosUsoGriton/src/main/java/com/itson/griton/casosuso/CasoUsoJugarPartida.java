package com.itson.griton.casosuso;

import com.itson.protocolo.dto.CartaDTO;
import com.itson.protocolo.dto.CasillaDTO;
import com.itson.protocolo.dto.JugadaDTO;
import com.itson.protocolo.dto.Mensaje;
import com.itson.protocolo.dto.RegistroDTO;
import com.itson.protocolo.mensajes.TipoMensaje;
import com.itson.servidor.dominio.entidades.Carta;
import com.itson.servidor.dominio.entidades.Jugador;
import com.itson.servidor.dominio.IPartida;
import com.itson.servidor.dominio.enums.TipoJugada;

public class CasoUsoJugarPartida implements IJuegoGriton {

    private static final int ID_GRITON = -1;

    private IPartida partida;
    private INotificadorCartas notificador;

    public void setPartida(IPartida partida) {
        this.partida = partida;
    }

    public void setNotificador(INotificadorCartas notificador) {
        this.notificador = notificador;
    }

    @Override
    public void gritarCarta() {
        Carta carta = partida.getMazo().sacarCarta();
        if (carta == null) {
            reenviarAJugadores(new Mensaje(TipoMensaje.FIN_MAZO, ID_GRITON, null), ID_GRITON);
            return;
        }
        partida.registrarCartaGritada(carta);
        reenviarAJugadores(new Mensaje(TipoMensaje.CARTA_CANTADA, ID_GRITON, new CartaDTO(carta.getNumero(), carta.getNombre(), carta.getImagen())), ID_GRITON);
    }

    @Override
    public void jugadorRegistrado(int idJugador, String ip, RegistroDTO registro) {
        partida.registrarJugador(idJugador, registro.nombre(), registro.avatar(), ip, registro.puerto());
    }

    @Override
    public void casillaMarcadaRecibida(int idJugador, CasillaDTO casilla) {
        partida.registrarMarca(idJugador, casilla.fila(), casilla.columna());
        reenviarAJugadores(new Mensaje(TipoMensaje.MARCAR_CASILLA, idJugador, casilla), idJugador);
    }

    @Override
    public void jugadaReclamadaRecibida(int idJugador, JugadaDTO jugada) {
        partida.registrarMarca(idJugador, TipoJugada.valueOf(jugada.tipo()));
        reenviarAJugadores(new Mensaje(TipoMensaje.RECLAMAR_JUGADA, idJugador, jugada), idJugador);
    }

    @Override
    public boolean hayCartas() {
        return partida.getMazo().hayDisponibles();
    }

    @Override
    public boolean hayJugadores() {
        return partida.hayJugadores();
    }

    private void reenviarAJugadores(Mensaje m, int idExcluido) {
        for (Jugador jugador : partida.getJugadores()) {
            if (jugador.getId() != idExcluido) {
                notificador.notificar(m, jugador.getIp(), jugador.getPuerto());
            }
        }
    }
}
