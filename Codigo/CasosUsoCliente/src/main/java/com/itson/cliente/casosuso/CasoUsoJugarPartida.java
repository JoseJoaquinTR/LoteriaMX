package com.itson.cliente.casosuso;

import com.itson.cliente.casosuso.dto.CasillaJuegoDTO;
import com.itson.cliente.casosuso.dto.JugadorJuegoDTO;
import com.itson.cliente.casosuso.dto.ResultadoJugadaDTO;
import com.itson.cliente.casosuso.dto.TipoJugadaDTO;
import com.itson.cliente.dominio.IDominio;
import com.itson.cliente.dominio.ResultadoJugada;
import com.itson.cliente.dominio.TipoJugada;
import com.itson.protocolo.dto.CartaDTO;
import com.itson.protocolo.dto.CasillaDTO;
import com.itson.protocolo.dto.FinPartidaDTO;
import com.itson.protocolo.dto.InicioJuegoDTO;
import com.itson.protocolo.dto.JugadaDTO;
import com.itson.protocolo.dto.JugadorPartidaDTO;
import com.itson.protocolo.dto.Mensaje;
import com.itson.protocolo.dto.RegistroDTO;
import com.itson.protocolo.mensajes.TipoMensaje;
import java.util.ArrayList;
import java.util.List;

/**
 * Caso de uso Jugar partida del cliente. Coordina dominio, red y vista; no
 * tiene reglas del juego. Todo lo que llega del servidor pasa primero por el
 * dominio y despues se avisa a la vista.
 */
class CasoUsoJugarPartida implements ICasoUsoCliente {

    private static final int LADO_TABLERO = 4;

    private final IDominio dominio;
    private IEmisorRed emisorRed;
    private IObservadorPartida observador;
    private JugadorJuegoDTO jugadorLocal;

    CasoUsoJugarPartida(IDominio dominio) {
        this.dominio = dominio;
    }

    @Override
    public void setEmisorRed(IEmisorRed emisorRed) {
        this.emisorRed = emisorRed;
    }

    @Override
    public void setObservador(IObservadorPartida observador) {
        this.observador = observador;
    }

    @Override
    public JugadorJuegoDTO crearJugador(int id, String nombre, String avatar) {
        jugadorLocal = MapeadorDTO.aDTO(dominio.crearJugadorLocal(id, nombre, avatar));
        return jugadorLocal;
    }

    @Override
    public void unirseAPartida() {
        CartaDTO[] tablero = MapeadorDTO.aTablero(jugadorLocal, LADO_TABLERO);
        RegistroDTO registro = new RegistroDTO(jugadorLocal.nombre(), jugadorLocal.avatar(), tablero);
        emisorRed.enviar(new Mensaje(TipoMensaje.REGISTRAR_JUGADOR, jugadorLocal.id(), registro));
    }

    @Override
    public boolean marcarCasilla(CasillaJuegoDTO casilla) {
        if (!dominio.marcarCasilla(casilla.fila(), casilla.columna())) {
            return false;
        }
        CasillaDTO dto = new CasillaDTO(casilla.fila(), casilla.columna());
        emisorRed.enviar(new Mensaje(TipoMensaje.MARCAR_CASILLA, jugadorLocal.id(), dto));
        return true;
    }

    @Override
    public ResultadoJugadaDTO marcarJugada(TipoJugadaDTO tipo) {
        TipoJugada jugada = MapeadorDTO.aTipoJugada(tipo);
        ResultadoJugada resultado = dominio.reclamarJugada(jugada);
        if (resultado == ResultadoJugada.VALIDA) {
            JugadaDTO dto = new JugadaDTO(MapeadorDTO.aTipoPuntaje(jugada));
            emisorRed.enviar(new Mensaje(TipoMensaje.RECLAMAR_JUGADA, jugadorLocal.id(), dto));
        }
        return MapeadorDTO.aDTO(resultado);
    }

    @Override
    public void juegoIniciado(InicioJuegoDTO inicio) {
        List<JugadorJuegoDTO> remotos = new ArrayList<>();
        for (JugadorPartidaDTO jugador : inicio.jugadores()) {
            if (jugador.id() != jugadorLocal.id()) {
                remotos.add(MapeadorDTO.aDTO(jugador, LADO_TABLERO));
            }
        }
        observador.jugadoresPartida(remotos);
    }

    @Override
    public void cartaRecibida(CartaDTO carta) {
        dominio.guardarCartaHistorial(carta.numero(), carta.nombre(), carta.imagen());
        observador.cartaGritada(MapeadorDTO.aDTO(carta));
    }

    @Override
    public void casillaMarcadaRecibida(int idJugador, CasillaDTO casilla) {
        if (idJugador != jugadorLocal.id()) {
            observador.casillaMarcada(idJugador, new CasillaJuegoDTO(casilla.fila(), casilla.columna(), null));
        }
    }

    @Override
    public void jugadaReclamadaRecibida(int idJugador, JugadaDTO jugada) {
        if (idJugador != jugadorLocal.id()) {
            dominio.registrarJugadaDeOtro(MapeadorDTO.aTipoJugada(jugada.tipo()));
            observador.jugadaMarcada(idJugador, MapeadorDTO.aDTO(jugada.tipo()));
        }
    }

    @Override
    public void jugadaRechazadaRecibida(JugadaDTO jugada) {
        observador.jugadaRechazada(MapeadorDTO.aDTO(jugada.tipo()));
    }

    @Override
    public void partidaTerminada(FinPartidaDTO fin) {
        observador.partidaTerminada(MapeadorDTO.aDTO(fin));
    }
}
